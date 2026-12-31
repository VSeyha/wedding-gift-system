package com.wedding.gift.dto.response;

import com.wedding.gift.constant.DisplayMode;

public record WeddingGiftWebSocketMessage(
        String event,
        LatestWeddingGiftResponse data,
        DisplayMode displayMode
) {
    public static final String EVENT_CREATED = "WEDDING_GIFT_CREATED";
    public static final String EVENT_UPDATED = "WEDDING_GIFT_UPDATED";
    public static final String EVENT_DELETED = "WEDDING_GIFT_DELETED";
    public static final String EVENT_DISPLAY_MODE_CHANGED = "DISPLAY_MODE_CHANGED";
    public static final String EVENT_DISPLAY_SELECTED = "WEDDING_GIFT_DISPLAY_SELECTED";

    public WeddingGiftWebSocketMessage(String event, LatestWeddingGiftResponse data) {
        this(event, data, DisplayMode.LATEST_GUEST);
    }
}
