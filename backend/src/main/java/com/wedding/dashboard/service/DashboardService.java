package com.wedding.dashboard.service;

import com.wedding.dashboard.dto.DashboardStatsResponse;
import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.constant.WeddingPaymentMethod;
import com.wedding.gift.repository.WeddingGiftRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Service
public class DashboardService {

    private final WeddingGiftRepository repository;
    private final ZoneId appZoneId;

    public DashboardService(
            WeddingGiftRepository repository,
            @Value("${app.timezone:Asia/Phnom_Penh}") String timezone
    ) {
        this.repository = repository;
        this.appZoneId = ZoneId.of(timezone);
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats(boolean includeFinancialTotals) {
        LocalDate today = LocalDate.now(appZoneId);
        OffsetDateTime startOfToday = today.atStartOfDay(appZoneId).toOffsetDateTime();
        OffsetDateTime startOfTomorrow = today.plusDays(1).atStartOfDay(appZoneId).toOffsetDateTime();

        long totalGifts = repository.countByDeletedAtIsNull();
        long groomGuests = repository.countByGuestTypeAndDeletedAtIsNull(WeddingGuestType.GROOM);
        long brideGuests = repository.countByGuestTypeAndDeletedAtIsNull(WeddingGuestType.BRIDE);
        long todayGifts = repository.countActiveBetween(startOfToday, startOfTomorrow);
        long cashGifts = repository.countByPaymentMethodAndDeletedAtIsNull(WeddingPaymentMethod.CASH);
        long qrGifts = repository.countByPaymentMethodAndDeletedAtIsNull(WeddingPaymentMethod.QR);

        if (!includeFinancialTotals) {
            return new DashboardStatsResponse(
                    totalGifts,
                    groomGuests,
                    brideGuests,
                    null,
                    null,
                    todayGifts,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    cashGifts,
                    qrGifts,
                    null,
                    null,
                    null,
                    null,
                    false
            );
        }

        BigDecimal totalUsd = scaleUsd(repository.sumAmountByCurrency(WeddingCurrency.USD));
        BigDecimal totalKhr = scaleKhr(repository.sumAmountByCurrency(WeddingCurrency.KHR));

        BigDecimal groomTotalUsd = scaleUsd(repository.sumAmountByGuestTypeAndCurrency(WeddingGuestType.GROOM, WeddingCurrency.USD));
        BigDecimal groomTotalKhr = scaleKhr(repository.sumAmountByGuestTypeAndCurrency(WeddingGuestType.GROOM, WeddingCurrency.KHR));
        BigDecimal brideTotalUsd = scaleUsd(repository.sumAmountByGuestTypeAndCurrency(WeddingGuestType.BRIDE, WeddingCurrency.USD));
        BigDecimal brideTotalKhr = scaleKhr(repository.sumAmountByGuestTypeAndCurrency(WeddingGuestType.BRIDE, WeddingCurrency.KHR));

        BigDecimal todayUsd = scaleUsd(repository.sumActiveBetweenByCurrency(WeddingCurrency.USD, startOfToday, startOfTomorrow));
        BigDecimal todayKhr = scaleKhr(repository.sumActiveBetweenByCurrency(WeddingCurrency.KHR, startOfToday, startOfTomorrow));

        BigDecimal cashTotalUsd = scaleUsd(repository.sumAmountByPaymentMethodAndCurrency(WeddingPaymentMethod.CASH, WeddingCurrency.USD));
        BigDecimal cashTotalKhr = scaleKhr(repository.sumAmountByPaymentMethodAndCurrency(WeddingPaymentMethod.CASH, WeddingCurrency.KHR));
        BigDecimal qrTotalUsd = scaleUsd(repository.sumAmountByPaymentMethodAndCurrency(WeddingPaymentMethod.QR, WeddingCurrency.USD));
        BigDecimal qrTotalKhr = scaleKhr(repository.sumAmountByPaymentMethodAndCurrency(WeddingPaymentMethod.QR, WeddingCurrency.KHR));

        return new DashboardStatsResponse(
                totalGifts,
                groomGuests,
                brideGuests,
                totalUsd,
                totalKhr,
                todayGifts,
                groomTotalUsd,
                groomTotalKhr,
                brideTotalUsd,
                brideTotalKhr,
                todayUsd,
                todayKhr,
                cashGifts,
                qrGifts,
                cashTotalUsd,
                cashTotalKhr,
                qrTotalUsd,
                qrTotalKhr,
                true
        );
    }

    private BigDecimal scaleUsd(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal scaleKhr(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(0, RoundingMode.HALF_UP);
    }
}
