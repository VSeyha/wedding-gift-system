package com.wedding.gift.dto.response;

import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.constant.WeddingPaymentMethod;
import com.wedding.gift.entity.WeddingGiftEntry;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

public record WeddingGiftResponse(
        Long id,
        String name,
        WeddingCurrency currency,
        BigDecimal amount,
        String guestFrom,
        WeddingGuestType guestType,
        WeddingPaymentMethod paymentMethod,
        UUID clientRequestId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long createdBy,
        Long updatedBy
) {
    public static WeddingGiftResponse from(WeddingGiftEntry entry, ZoneId zoneId) {
        return new WeddingGiftResponse(
                entry.getId(),
                entry.getName(),
                entry.getCurrency(),
                entry.getAmount(),
                entry.getGuestFrom(),
                entry.getGuestType(),
                entry.getPaymentMethod(),
                entry.getClientRequestId(),
                entry.getCreatedAt() != null ? entry.getCreatedAt().atZoneSameInstant(zoneId).toOffsetDateTime() : null,
                entry.getUpdatedAt() != null ? entry.getUpdatedAt().atZoneSameInstant(zoneId).toOffsetDateTime() : null,
                entry.getCreatedBy(),
                entry.getUpdatedBy()
        );
    }
}
