package com.ashutosh.subscription.service;

import com.ashutosh.subscription.entity.Payment;
import com.ashutosh.subscription.enums.PaymentMethod;
import com.ashutosh.subscription.enums.PaymentType;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {

    Payment processPayment(Long subscriptionId, BigDecimal amount, PaymentMethod method,PaymentType type);
    Payment refundPayment(Payment payment,BigDecimal refundAmount);
    Payment refundPaymentById(Long paymentId, String reason);
    List<Payment> getPaymentsBySubscription(Long subscriptionId);
}
