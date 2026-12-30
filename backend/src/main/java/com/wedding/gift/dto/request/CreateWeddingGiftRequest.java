package com.wedding.gift.dto.request;

import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.constant.WeddingPaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public class CreateWeddingGiftRequest {

    @NotBlank(message = "Guest name is required")
    @Size(max = 255, message = "Guest name must not exceed 255 characters")
    private String name;

    @NotNull(message = "Currency must be USD or KHR")
    private WeddingCurrency currency;

    @NotNull(message = "Gift amount is required")
    @DecimalMin(value = "0.01", message = "Gift amount must be greater than zero")
    @Digits(integer = 13, fraction = 2, message = "Gift amount can have at most 2 decimal places")
    private BigDecimal amount;

    @NotBlank(message = "Guest location is required")
    @Size(max = 255, message = "Guest location must not exceed 255 characters")
    private String guestFrom;

    @NotNull(message = "Guest type must be GROOM or BRIDE")
    private WeddingGuestType guestType;

    @NotNull(message = "Payment method must be CASH or QR")
    private WeddingPaymentMethod paymentMethod = WeddingPaymentMethod.CASH;

    private UUID clientRequestId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public WeddingCurrency getCurrency() {
        return currency;
    }

    public void setCurrency(WeddingCurrency currency) {
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getGuestFrom() {
        return guestFrom;
    }

    public void setGuestFrom(String guestFrom) {
        this.guestFrom = guestFrom;
    }

    public WeddingGuestType getGuestType() {
        return guestType;
    }

    public void setGuestType(WeddingGuestType guestType) {
        this.guestType = guestType;
    }

    public WeddingPaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(WeddingPaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public UUID getClientRequestId() {
        return clientRequestId;
    }

    public void setClientRequestId(UUID clientRequestId) {
        this.clientRequestId = clientRequestId;
    }
}
