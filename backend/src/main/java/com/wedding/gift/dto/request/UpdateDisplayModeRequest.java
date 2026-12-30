package com.wedding.gift.dto.request;

import com.wedding.gift.constant.DisplayMode;
import jakarta.validation.constraints.NotNull;

public record UpdateDisplayModeRequest(
        @NotNull(message = "Display mode must be LATEST_GUEST or WELCOME")
        DisplayMode mode
) {
}
