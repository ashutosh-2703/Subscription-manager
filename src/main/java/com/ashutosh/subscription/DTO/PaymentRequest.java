package com.ashutosh.subscription.DTO;

import com.ashutosh.subscription.enums.PaymentMethod;
import com.ashutosh.subscription.enums.PaymentType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {

    private Long subscriptionId;
    private BigDecimal amount;
    private PaymentMethod method;
    private PaymentType type;
}
