package com.wedding.dashboard.dto;

import java.math.BigDecimal;

public record DashboardStatsResponse(
        long totalGifts,
        long groomGuests,
        long brideGuests,
        BigDecimal totalUsd,
        BigDecimal totalKhr,
        long todayGifts,
        BigDecimal groomTotalUsd,
        BigDecimal groomTotalKhr,
        BigDecimal brideTotalUsd,
        BigDecimal brideTotalKhr,
        BigDecimal todayUsd,
        BigDecimal todayKhr,
        long cashGifts,
        long qrGifts,
        BigDecimal cashTotalUsd,
        BigDecimal cashTotalKhr,
        BigDecimal qrTotalUsd,
        BigDecimal qrTotalKhr,
        boolean canViewFinancialTotals
) {
}
