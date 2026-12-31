package com.wedding.gift.service;

import com.wedding.config.ResourceNotFoundException;
import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.constant.WeddingPaymentMethod;
import com.wedding.gift.dto.request.CreateWeddingGiftRequest;
import com.wedding.gift.dto.request.UpdateWeddingGiftRequest;
import com.wedding.gift.dto.response.LatestWeddingGiftResponse;
import com.wedding.gift.dto.response.WeddingGiftPageResponse;
import com.wedding.gift.dto.response.WeddingGiftResponse;
import com.wedding.gift.dto.response.WeddingGiftWebSocketMessage;
import com.wedding.gift.entity.WeddingGiftEntry;
import com.wedding.gift.event.WeddingGiftChangedEvent;
import com.wedding.gift.repository.WeddingGiftRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class WeddingGiftService {

    private final WeddingGiftRepository repository;
    private final ApplicationEventPublisher eventPublisher;
    private final DisplayStateService displayStateService;
    private final ZoneId appZoneId;

    public WeddingGiftService(
            WeddingGiftRepository repository,
            ApplicationEventPublisher eventPublisher,
            DisplayStateService displayStateService,
            @Value("${app.timezone:Asia/Phnom_Penh}") String timezone
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.displayStateService = displayStateService;
        this.appZoneId = ZoneId.of(timezone);
    }

    public record CreateGiftResult(WeddingGiftResponse gift, boolean created) {
    }

    @Transactional
    public CreateGiftResult createGift(CreateWeddingGiftRequest request, Long operatorId) {
        String normalizedName = normalizeText(request.getName(), "Guest name is required");
        String normalizedGuestFrom = normalizeText(request.getGuestFrom(), "Guest location is required");
        BigDecimal normalizedAmount = validateAndNormalizeAmount(request.getCurrency(), request.getAmount());

        UUID clientRequestId = request.getClientRequestId() != null
                ? request.getClientRequestId()
                : UUID.randomUUID();

        Optional<WeddingGiftEntry> existing = repository.findByClientRequestId(clientRequestId);
        if (existing.isPresent()) {
            return new CreateGiftResult(WeddingGiftResponse.from(existing.get(), appZoneId), false);
        }

        WeddingGiftEntry entry = new WeddingGiftEntry();
        entry.setName(normalizedName);
        entry.setCurrency(request.getCurrency());
        entry.setAmount(normalizedAmount);
        entry.setGuestFrom(normalizedGuestFrom);
        entry.setGuestType(request.getGuestType());
        entry.setPaymentMethod(request.getPaymentMethod());
        entry.setClientRequestId(clientRequestId);
        entry.setCreatedBy(operatorId);
        entry.setUpdatedBy(operatorId);

        try {
            WeddingGiftEntry saved = repository.saveAndFlush(entry);
            LatestWeddingGiftResponse latest = LatestWeddingGiftResponse.from(saved, appZoneId);
            eventPublisher.publishEvent(new WeddingGiftChangedEvent(
                    WeddingGiftWebSocketMessage.EVENT_CREATED,
                    latest
            ));
            return new CreateGiftResult(WeddingGiftResponse.from(saved, appZoneId), true);
        } catch (DataIntegrityViolationException ex) {
            Optional<WeddingGiftEntry> concurrent = repository.findByClientRequestId(clientRequestId);
            if (concurrent.isPresent()) {
                return new CreateGiftResult(WeddingGiftResponse.from(concurrent.get(), appZoneId), false);
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public WeddingGiftPageResponse listGifts(
            String search,
            WeddingGuestType guestType,
            WeddingCurrency currency,
            WeddingPaymentMethod paymentMethod,
            String guestFrom,
            LocalDate dateFrom,
            LocalDate dateTo,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 200);
        Sort sort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
        Specification<WeddingGiftEntry> spec = buildFilterSpec(search, guestType, currency, paymentMethod, guestFrom, dateFrom, dateTo);

        Page<WeddingGiftEntry> result = repository.findAll(spec, PageRequest.of(safePage, safeSize, sort));
        List<WeddingGiftResponse> items = result.getContent().stream()
                .map(entry -> WeddingGiftResponse.from(entry, appZoneId))
                .toList();

        return new WeddingGiftPageResponse(
                items,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public List<WeddingGiftEntry> findAllForExport(
            String search,
            WeddingGuestType guestType,
            WeddingCurrency currency,
            WeddingPaymentMethod paymentMethod,
            String guestFrom,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        Sort sort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
        Specification<WeddingGiftEntry> spec = buildFilterSpec(search, guestType, currency, paymentMethod, guestFrom, dateFrom, dateTo);
        return repository.findAll(spec, sort);
    }

    @Transactional(readOnly = true)
    public WeddingGiftResponse getGiftById(Long id) {
        WeddingGiftEntry entry = repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wedding gift not found with id: " + id));
        return WeddingGiftResponse.from(entry, appZoneId);
    }

    @Transactional(readOnly = true)
    public LatestWeddingGiftResponse getLatestViewById(Long id) {
        WeddingGiftEntry entry = repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wedding gift not found with id: " + id));
        return LatestWeddingGiftResponse.from(entry, appZoneId);
    }

    @Transactional(readOnly = true)
    public Optional<LatestWeddingGiftResponse> findLatestViewById(Long id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .map(entry -> LatestWeddingGiftResponse.from(entry, appZoneId));
    }

    @Transactional(readOnly = true)
    public Optional<LatestWeddingGiftResponse> getLatestGift() {
        return repository.findFirstByDeletedAtIsNullOrderByCreatedAtDescIdDesc()
                .map(entry -> LatestWeddingGiftResponse.from(entry, appZoneId));
    }

    @Transactional(readOnly = true)
    public List<String> suggestLocations(String query, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        String trimmed = query != null ? query.trim() : null;
        return repository.findSuggestedLocations(trimmed, PageRequest.of(0, safeLimit));
    }

    @Transactional
    public WeddingGiftResponse updateGift(Long id, UpdateWeddingGiftRequest request, Long operatorId) {
        WeddingGiftEntry entry = repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wedding gift not found with id: " + id));

        String normalizedName = normalizeText(request.getName(), "Guest name is required");
        String normalizedGuestFrom = normalizeText(request.getGuestFrom(), "Guest location is required");
        BigDecimal normalizedAmount = validateAndNormalizeAmount(request.getCurrency(), request.getAmount());

        entry.setName(normalizedName);
        entry.setCurrency(request.getCurrency());
        entry.setAmount(normalizedAmount);
        entry.setGuestFrom(normalizedGuestFrom);
        entry.setGuestType(request.getGuestType());
        entry.setPaymentMethod(request.getPaymentMethod());
        entry.setUpdatedBy(operatorId);

        WeddingGiftEntry saved = repository.saveAndFlush(entry);

        // Broadcast update if this record is currently pinned on display OR is the latest active gift
        Long pinnedId = displayStateService.getPinnedGiftId();
        boolean isDisplayed = pinnedId != null
                ? pinnedId.equals(saved.getId())
                : repository.findFirstByDeletedAtIsNullOrderByCreatedAtDescIdDesc()
                        .map(latest -> latest.getId().equals(saved.getId()))
                        .orElse(false);

        if (isDisplayed) {
            eventPublisher.publishEvent(new WeddingGiftChangedEvent(
                    WeddingGiftWebSocketMessage.EVENT_UPDATED,
                    LatestWeddingGiftResponse.from(saved, appZoneId)
            ));
        }

        return WeddingGiftResponse.from(saved, appZoneId);
    }

    @Transactional
    public void softDeleteGift(Long id, Long operatorId) {
        WeddingGiftEntry entry = repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wedding gift not found with id: " + id));

        Long pinnedId = displayStateService.getPinnedGiftId();
        boolean wasPinned = pinnedId != null && pinnedId.equals(entry.getId());
        boolean wasLatest = pinnedId == null && repository.findFirstByDeletedAtIsNullOrderByCreatedAtDescIdDesc()
                .map(latest -> latest.getId().equals(entry.getId()))
                .orElse(false);

        entry.setDeletedAt(OffsetDateTime.now(ZoneOffset.UTC));
        entry.setUpdatedBy(operatorId);
        repository.saveAndFlush(entry);

        if (wasPinned) {
            displayStateService.clearPinnedGift();
        }

        if (wasPinned || wasLatest) {
            LatestWeddingGiftResponse nextLatest = repository.findFirstByDeletedAtIsNullOrderByCreatedAtDescIdDesc()
                    .map(next -> LatestWeddingGiftResponse.from(next, appZoneId))
                    .orElse(null);
            eventPublisher.publishEvent(new WeddingGiftChangedEvent(
                    WeddingGiftWebSocketMessage.EVENT_DELETED,
                    nextLatest
            ));
        }
    }

    public ZoneId getAppZoneId() {
        return appZoneId;
    }

    private Specification<WeddingGiftEntry> buildFilterSpec(
            String search,
            WeddingGuestType guestType,
            WeddingCurrency currency,
            WeddingPaymentMethod paymentMethod,
            String guestFrom,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isNull(root.get("deletedAt")));

            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), pattern));
            }
            if (guestType != null) {
                predicates.add(cb.equal(root.get("guestType"), guestType));
            }
            if (currency != null) {
                predicates.add(cb.equal(root.get("currency"), currency));
            }
            if (paymentMethod != null) {
                predicates.add(cb.equal(root.get("paymentMethod"), paymentMethod));
            }
            if (guestFrom != null && !guestFrom.trim().isEmpty()) {
                String pattern = "%" + guestFrom.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("guestFrom")), pattern));
            }
            if (dateFrom != null) {
                OffsetDateTime start = dateFrom.atStartOfDay(appZoneId).toOffsetDateTime();
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
            }
            if (dateTo != null) {
                OffsetDateTime endExclusive = dateTo.plusDays(1).atStartOfDay(appZoneId).toOffsetDateTime();
                predicates.add(cb.lessThan(root.get("createdAt"), endExclusive));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private String normalizeText(String raw, String emptyMessage) {
        if (raw == null) {
            throw new IllegalArgumentException(emptyMessage);
        }
        String normalized = raw.trim().replaceAll("\\s+", " ");
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(emptyMessage);
        }
        return normalized;
    }

    private BigDecimal validateAndNormalizeAmount(WeddingCurrency currency, BigDecimal amount) {
        if (currency == null) {
            throw new IllegalArgumentException("Currency must be USD or KHR");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Gift amount must be greater than zero");
        }

        BigDecimal stripped = amount.stripTrailingZeros();
        if (currency == WeddingCurrency.KHR) {
            if (stripped.scale() > 0) {
                throw new IllegalArgumentException("KHR amount must be a whole number");
            }
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        }

        if (stripped.scale() > 2) {
            throw new IllegalArgumentException("USD amount can have at most 2 decimal places");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
