package com.wedding.gift.event;

import com.wedding.config.WebSocketConfig;
import com.wedding.gift.constant.DisplayMode;
import com.wedding.gift.dto.response.WeddingGiftWebSocketMessage;
import com.wedding.gift.service.DisplayStateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class WeddingGiftEventListener {

    private static final Logger log = LoggerFactory.getLogger(WeddingGiftEventListener.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final DisplayStateService displayStateService;

    public WeddingGiftEventListener(
            SimpMessagingTemplate messagingTemplate,
            DisplayStateService displayStateService
    ) {
        this.messagingTemplate = messagingTemplate;
        this.displayStateService = displayStateService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onWeddingGiftChanged(WeddingGiftChangedEvent event) {
        if (WeddingGiftWebSocketMessage.EVENT_CREATED.equals(event.eventType())) {
            displayStateService.setModeQuietly(DisplayMode.LATEST_GUEST);
            displayStateService.clearPinnedGift();
        }

        DisplayMode currentMode = displayStateService.getMode();
        WeddingGiftWebSocketMessage payload = new WeddingGiftWebSocketMessage(
                event.eventType(),
                event.latestGift(),
                currentMode
        );
        log.debug("Broadcasting {} on {} (giftId={}, mode={})",
                event.eventType(),
                WebSocketConfig.LATEST_GIFT_TOPIC,
                event.latestGift() != null ? event.latestGift().id() : null,
                currentMode);
        messagingTemplate.convertAndSend(WebSocketConfig.LATEST_GIFT_TOPIC, payload);
    }
}
