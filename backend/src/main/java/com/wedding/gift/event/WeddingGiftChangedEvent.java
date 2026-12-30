package com.wedding.gift.event;

import com.wedding.gift.dto.response.LatestWeddingGiftResponse;

public record WeddingGiftChangedEvent(
        String eventType,
        LatestWeddingGiftResponse latestGift
) {
}
