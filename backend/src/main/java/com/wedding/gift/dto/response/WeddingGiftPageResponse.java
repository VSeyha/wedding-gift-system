package com.wedding.gift.dto.response;

import java.util.List;

public record WeddingGiftPageResponse(
        List<WeddingGiftResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
