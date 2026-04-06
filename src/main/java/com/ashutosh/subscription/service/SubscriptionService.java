package com.ashutosh.subscription.service;

import com.ashutosh.subscription.DTO.SubscriptionResponse;
import com.ashutosh.subscription.enums.PaymentMethod;
import com.ashutosh.subscription.enums.PaymentType;

import java.util.List;


public interface SubscriptionService {

    SubscriptionResponse createSubscription(Long userId, Long planId, String couponCode, PaymentMethod method, PaymentType type);
    SubscriptionResponse cancelSubscription(Long subscriptionId);
    SubscriptionResponse changePlan(Long subscriptionId,Long newPlanId,PaymentMethod method);
    SubscriptionResponse getSubscriptionById(Long subscriptionId);
    List<SubscriptionResponse> getAllSubscriptions();

}
