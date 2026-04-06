package com.ashutosh.subscription.DTO;

import com.ashutosh.subscription.enums.PaymentMethod;
import com.ashutosh.subscription.enums.PaymentType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubscriptionRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long planId;

    private String couponCode;

    @NotNull
    private PaymentMethod method;

    @NotNull
    private PaymentType type;
}
