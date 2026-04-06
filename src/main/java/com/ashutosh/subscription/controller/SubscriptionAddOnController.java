package com.ashutosh.subscription.controller;

import com.ashutosh.subscription.DTO.AddOnBillingResponse;
import com.ashutosh.subscription.DTO.AttachAddOnRequest;
import com.ashutosh.subscription.DTO.SubscriptionAddOnResponse;
import com.ashutosh.subscription.DTO.UsageRequest;
import com.ashutosh.subscription.entity.SubscriptionAddOns;
import com.ashutosh.subscription.service.SubscriptionAddOnService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
public class SubscriptionAddOnController {

    private final SubscriptionAddOnService subscriptionAddOnService;

    @PostMapping("/{id}/add-ons")
    public SubscriptionAddOnResponse attachAddOn(@PathVariable Long id, @RequestBody AttachAddOnRequest request){
        return subscriptionAddOnService.attachAddOn(id,request);
    }

    @PostMapping("/{id}/add-ons/{addOnId}/usage")
    public SubscriptionAddOnResponse recordUsage(@PathVariable Long id, @PathVariable Long addOnId, @RequestBody UsageRequest request){
        return subscriptionAddOnService.recordUsage(id,addOnId,request);
    }

    @GetMapping("/{id}/add-ons")
    public List<SubscriptionAddOnResponse> getSubscriptionAddOns(@PathVariable Long id){
        return subscriptionAddOnService.getSubscriptionAddOns(id);
    }

    @GetMapping("/{id}/add-ons/billing")
    public ResponseEntity<AddOnBillingResponse> calculateAddOnBilling(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionAddOnService.calculateCurrentCycleCharges(id));
    }
}
