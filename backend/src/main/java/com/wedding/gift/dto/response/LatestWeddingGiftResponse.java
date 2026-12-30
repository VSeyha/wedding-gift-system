package com.wedding.gift.dto.response;

import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.entity.WeddingGiftEntry;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public record LatestWeddingGiftResponse(
        Long id,
        String name,
        WeddingCurrency currency,
        BigDecimal amount,
        String guestFrom,
        WeddingGuestType guestType,
        OffsetDateTime createdAt
) {
    public static LatestWeddingGiftResponse from(WeddingGiftEntry entry, ZoneId zoneId) {
        return new LatestWeddingGiftResponse(
                entry.getId(),
                entry.getName(),
                entry.getCurrency(),
                entry.getAmount(),
                entry.getGuestFrom(),
                entry.getGuestType(),
                entry.getCreatedAt() != null ? entry.getCreatedAt().atZoneSameInstant(zoneId).toOffsetDateTime() : null
        );
    }
}
