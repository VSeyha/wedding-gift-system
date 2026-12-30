package com.wedding.gift.repository;

import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.constant.WeddingPaymentMethod;
import com.wedding.gift.entity.WeddingGiftEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WeddingGiftRepository extends JpaRepository<WeddingGiftEntry, Long>, JpaSpecificationExecutor<WeddingGiftEntry> {

    Optional<WeddingGiftEntry> findByClientRequestId(UUID clientRequestId);

    Optional<WeddingGiftEntry> findByIdAndDeletedAtIsNull(Long id);

    Optional<WeddingGiftEntry> findFirstByDeletedAtIsNullOrderByCreatedAtDescIdDesc();

    long countByDeletedAtIsNull();

    long countByGuestTypeAndDeletedAtIsNull(WeddingGuestType guestType);

    long countByPaymentMethodAndDeletedAtIsNull(WeddingPaymentMethod paymentMethod);

    @Query("""
            SELECT COALESCE(SUM(g.amount), 0)
            FROM WeddingGiftEntry g
            WHERE g.deletedAt IS NULL AND g.paymentMethod = :paymentMethod AND g.currency = :currency
            """)
    BigDecimal sumAmountByPaymentMethodAndCurrency(
            @Param("paymentMethod") WeddingPaymentMethod paymentMethod,
            @Param("currency") WeddingCurrency currency
    );

    @Query("""
            SELECT COALESCE(SUM(g.amount), 0)
            FROM WeddingGiftEntry g
            WHERE g.deletedAt IS NULL AND g.currency = :currency
            """)
    BigDecimal sumAmountByCurrency(@Param("currency") WeddingCurrency currency);

    @Query("""
            SELECT COALESCE(SUM(g.amount), 0)
            FROM WeddingGiftEntry g
            WHERE g.deletedAt IS NULL AND g.guestType = :guestType AND g.currency = :currency
            """)
    BigDecimal sumAmountByGuestTypeAndCurrency(
            @Param("guestType") WeddingGuestType guestType,
            @Param("currency") WeddingCurrency currency
    );

    @Query("""
            SELECT COUNT(g)
            FROM WeddingGiftEntry g
            WHERE g.deletedAt IS NULL
              AND g.createdAt >= :startOfDay
              AND g.createdAt < :endOfDay
            """)
    long countActiveBetween(
            @Param("startOfDay") OffsetDateTime startOfDay,
            @Param("endOfDay") OffsetDateTime endOfDay
    );

    @Query("""
            SELECT COALESCE(SUM(g.amount), 0)
            FROM WeddingGiftEntry g
            WHERE g.deletedAt IS NULL
              AND g.currency = :currency
              AND g.createdAt >= :startOfDay
              AND g.createdAt < :endOfDay
            """)
    BigDecimal sumActiveBetweenByCurrency(
            @Param("currency") WeddingCurrency currency,
            @Param("startOfDay") OffsetDateTime startOfDay,
            @Param("endOfDay") OffsetDateTime endOfDay
    );

    @Query("""
            SELECT g.guestFrom
            FROM WeddingGiftEntry g
            WHERE g.deletedAt IS NULL
              AND (:q IS NULL OR :q = '' OR LOWER(g.guestFrom) LIKE LOWER(CONCAT('%', :q, '%')))
            GROUP BY g.guestFrom
            ORDER BY COUNT(g) DESC, MAX(g.createdAt) DESC
            """)
    List<String> findSuggestedLocations(@Param("q") String q, Pageable pageable);
}
