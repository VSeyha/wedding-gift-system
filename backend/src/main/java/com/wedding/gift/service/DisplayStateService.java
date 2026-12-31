package com.wedding.gift.service;

import com.wedding.config.WebSocketConfig;
import com.wedding.gift.constant.DisplayMode;
import com.wedding.gift.dto.response.LatestWeddingGiftResponse;
import com.wedding.gift.dto.response.WeddingGiftWebSocketMessage;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Service
public class DisplayStateService {

    private final AtomicReference<DisplayMode> currentMode = new AtomicReference<>(DisplayMode.LATEST_GUEST);
    private final AtomicReference<Long> pinnedGiftId = new AtomicReference<>(null);
    private final SimpMessagingTemplate messagingTemplate;

    public DisplayStateService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public DisplayMode getMode() {
        return currentMode.get();
    }

    public Long getPinnedGiftId() {
        return pinnedGiftId.get();
    }

    public void setModeQuietly(DisplayMode mode) {
        currentMode.set(mode);
    }

    public void clearPinnedGift() {
        pinnedGiftId.set(null);
    }

    public void reset() {
        currentMode.set(DisplayMode.LATEST_GUEST);
        pinnedGiftId.set(null);
    }

    public DisplayMode setModeAndBroadcast(DisplayMode mode, LatestWeddingGiftResponse latestGift) {
        currentMode.set(mode);
        pinnedGiftId.set(null);
        WeddingGiftWebSocketMessage payload = new WeddingGiftWebSocketMessage(
                WeddingGiftWebSocketMessage.EVENT_DISPLAY_MODE_CHANGED,
                mode == DisplayMode.LATEST_GUEST ? latestGift : null,
                mode
        );
        messagingTemplate.convertAndSend(WebSocketConfig.LATEST_GIFT_TOPIC, payload);
        return mode;
    }

    public LatestWeddingGiftResponse displayGiftAndBroadcast(LatestWeddingGiftResponse gift) {
        currentMode.set(DisplayMode.LATEST_GUEST);
        pinnedGiftId.set(gift.id());
        WeddingGiftWebSocketMessage payload = new WeddingGiftWebSocketMessage(
                WeddingGiftWebSocketMessage.EVENT_DISPLAY_SELECTED,
                gift,
                DisplayMode.LATEST_GUEST
        );
        messagingTemplate.convertAndSend(WebSocketConfig.LATEST_GIFT_TOPIC, payload);
        return gift;
    }
}
