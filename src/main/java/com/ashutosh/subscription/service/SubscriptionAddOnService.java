package com.ashutosh.subscription.service;

import com.ashutosh.subscription.DTO.AddOnBillingResponse;
import com.ashutosh.subscription.DTO.AttachAddOnRequest;
import com.ashutosh.subscription.DTO.SubscriptionAddOnResponse;
import com.ashutosh.subscription.DTO.UsageRequest;
import com.ashutosh.subscription.entity.SubscriptionAddOns;

import java.util.List;

public interface SubscriptionAddOnService {

    SubscriptionAddOnResponse attachAddOn(Long subscriptionId, AttachAddOnRequest request);

    SubscriptionAddOnResponse recordUsage(Long subscriptionAddOnId, Long addOnId ,UsageRequest request);

    List<SubscriptionAddOnResponse> getSubscriptionAddOns(Long subscriptionId);

    AddOnBillingResponse calculateCurrentCycleCharges(Long subscriptionId);

}
