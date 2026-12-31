package com.wedding.gift.controller;

import com.wedding.auth.service.OperatorPrincipal;
import com.wedding.gift.constant.DisplayMode;
import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.constant.WeddingPaymentMethod;
import com.wedding.gift.dto.request.CreateWeddingGiftRequest;
import com.wedding.gift.dto.request.UpdateDisplayModeRequest;
import com.wedding.gift.dto.request.UpdateWeddingGiftRequest;
import com.wedding.gift.dto.response.DisplayModeResponse;
import com.wedding.gift.dto.response.LatestWeddingGiftResponse;
import com.wedding.gift.dto.response.WeddingGiftPageResponse;
import com.wedding.gift.dto.response.WeddingGiftResponse;
import com.wedding.gift.service.DisplayStateService;
import com.wedding.gift.service.WeddingGiftExportService;
import com.wedding.gift.service.WeddingGiftService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wedding-gifts")
public class WeddingGiftController {

    private static final DateTimeFormatter FILE_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final WeddingGiftService giftService;
    private final WeddingGiftExportService exportService;
    private final DisplayStateService displayStateService;

    public WeddingGiftController(
            WeddingGiftService giftService,
            WeddingGiftExportService exportService,
            DisplayStateService displayStateService
    ) {
        this.giftService = giftService;
        this.exportService = exportService;
        this.displayStateService = displayStateService;
    }

    @PostMapping
    public ResponseEntity<WeddingGiftResponse> createGift(
            @Valid @RequestBody CreateWeddingGiftRequest request,
            @RequestHeader(value = "X-Client-Request-Id", required = false) UUID headerRequestId,
            @AuthenticationPrincipal OperatorPrincipal principal
    ) {
        if (request.getClientRequestId() == null && headerRequestId != null) {
            request.setClientRequestId(headerRequestId);
        }
        Long operatorId = principal != null ? principal.getId() : null;
        WeddingGiftService.CreateGiftResult result = giftService.createGift(request, operatorId);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.gift());
    }

    @GetMapping
    public ResponseEntity<WeddingGiftPageResponse> listGifts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) WeddingGuestType guestType,
            @RequestParam(required = false) WeddingCurrency currency,
            @RequestParam(required = false) WeddingPaymentMethod paymentMethod,
            @RequestParam(required = false) String guestFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(giftService.listGifts(
                search, guestType, currency, paymentMethod, guestFrom, dateFrom, dateTo, page, size
        ));
    }

    @GetMapping("/latest")
    public ResponseEntity<LatestWeddingGiftResponse> getLatestGift() {
        Long pinnedId = displayStateService.getPinnedGiftId();
        if (pinnedId != null) {
            var pinned = giftService.findLatestViewById(pinnedId);
            if (pinned.isPresent()) {
                return ResponseEntity.ok(pinned.get());
            }
            displayStateService.clearPinnedGift();
        }
        return giftService.getLatestGift()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/locations")
    public ResponseEntity<List<String>> suggestLocations(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "15") int limit
    ) {
        return ResponseEntity.ok(giftService.suggestLocations(q, limit));
    }

    @GetMapping("/display-mode")
    public ResponseEntity<DisplayModeResponse> getDisplayMode() {
        return ResponseEntity.ok(new DisplayModeResponse(displayStateService.getMode()));
    }

    @PutMapping("/display-mode")
    public ResponseEntity<DisplayModeResponse> updateDisplayMode(
            @Valid @RequestBody UpdateDisplayModeRequest request
    ) {
        LatestWeddingGiftResponse latestGift = giftService.getLatestGift().orElse(null);
        DisplayMode mode = displayStateService.setModeAndBroadcast(request.mode(), latestGift);
        return ResponseEntity.ok(new DisplayModeResponse(mode));
    }

    @PostMapping("/{id}/display")
    public ResponseEntity<LatestWeddingGiftResponse> displayGiftOnSecondMonitor(@PathVariable Long id) {
        LatestWeddingGiftResponse gift = giftService.getLatestViewById(id);
        return ResponseEntity.ok(displayStateService.displayGiftAndBroadcast(gift));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WeddingGiftResponse> getGift(@PathVariable Long id) {
        return ResponseEntity.ok(giftService.getGiftById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WeddingGiftResponse> updateGift(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWeddingGiftRequest request,
            @AuthenticationPrincipal OperatorPrincipal principal
    ) {
        Long operatorId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(giftService.updateGift(id, request, operatorId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGift(
            @PathVariable Long id,
            @AuthenticationPrincipal OperatorPrincipal principal
    ) {
        Long operatorId = principal != null ? principal.getId() : null;
        giftService.softDeleteGift(id, operatorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportGifts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) WeddingGuestType guestType,
            @RequestParam(required = false) WeddingCurrency currency,
            @RequestParam(required = false) WeddingPaymentMethod paymentMethod,
            @RequestParam(required = false) String guestFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        byte[] content = exportService.exportToExcel(search, guestType, currency, paymentMethod, guestFrom, dateFrom, dateTo);
        String filename = "wedding-gifts-" + OffsetDateTime.now(giftService.getAppZoneId()).format(FILE_TIMESTAMP) + ".xlsx";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        ));
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
        headers.setContentLength(content.length);

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }
}
