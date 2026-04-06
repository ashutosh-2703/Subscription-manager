package com.ashutosh.subscription.service.impl;

import com.ashutosh.subscription.DTO.*;
import com.ashutosh.subscription.entity.AddOns;
import com.ashutosh.subscription.entity.Subscription;
import com.ashutosh.subscription.entity.SubscriptionAddOns;
import com.ashutosh.subscription.exception.BadRequestException;
import com.ashutosh.subscription.exception.ResourceNotFoundException;
import com.ashutosh.subscription.repository.AddOnRepository;
import com.ashutosh.subscription.repository.SubscriptionAddOnRepository;
import com.ashutosh.subscription.repository.SubscriptionRepository;
import com.ashutosh.subscription.service.SubscriptionAddOnService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class SubscriptionAddOnServiceImpl implements SubscriptionAddOnService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionAddOnRepository subscriptionAddOnRepository;
    private final AddOnRepository addOnRepository;

    @Override
    public SubscriptionAddOnResponse attachAddOn(Long subscriptionId, AttachAddOnRequest request) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId).orElseThrow(()-> new ResourceNotFoundException("Subscription not found"));

        AddOns addOns = addOnRepository.findById(request.getAddOnId()).orElseThrow(()->new ResourceNotFoundException("Add-Ons not found"));

        LocalDate startDate = subscription.getStartDate();
        LocalDate endDate = subscription.getEndDate();

        SubscriptionAddOns subscriptionAddOns = new SubscriptionAddOns();
        subscriptionAddOns.setSubscription(subscription);
        subscriptionAddOns.setAddOns(addOns);
        subscriptionAddOns.setUnitsIncluded(request.getUnitsIncluded());
        subscriptionAddOns.setUnitsUsed(0);
        subscriptionAddOns.setBillingCycleStart(startDate);
        subscriptionAddOns.setBillingCycleEnd(endDate);

        if (subscriptionAddOnRepository
                .existsBySubscription_IdAndAddOns_IdAndBillingCycleStart(
                        subscriptionId,
                        request.getAddOnId(),
                        startDate
                )) {
            throw new BadRequestException("Add-on already attached for this cycle");
        }
        SubscriptionAddOns saved = subscriptionAddOnRepository.save(subscriptionAddOns);
        SubscriptionAddOnResponse response = new SubscriptionAddOnResponse();
        response.setId(saved.getId());
        response.setSubscriptionId(subscription.getId());
        response.setAddOnId(addOns.getId());
        response.setAddOnName(addOns.getName());
        response.setUnitsIncluded(saved.getUnitsIncluded());
        response.setUnitsUsed(saved.getUnitsUsed());
        response.setBillingCycleStart(saved.getBillingCycleStart());
        response.setBillingCycleEnd(saved.getBillingCycleEnd());

        return response;
    }

    @Override
    public SubscriptionAddOnResponse recordUsage(Long subscriptionId, Long addOnId, UsageRequest request) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        LocalDate startDate = subscription.getStartDate();

        SubscriptionAddOns addOn = subscriptionAddOnRepository
                .findBySubscription_IdAndAddOns_IdAndBillingCycleStart(
                        subscriptionId,
                        addOnId,
                        startDate
                )
                .orElseThrow(() -> new ResourceNotFoundException("Add-on not attached"));

        addOn.setUnitsUsed(addOn.getUnitsUsed() + request.getUnits());

        SubscriptionAddOns saved = subscriptionAddOnRepository.save(addOn);

        SubscriptionAddOnResponse response = new SubscriptionAddOnResponse();
        response.setId(saved.getId());
        response.setSubscriptionId(saved.getSubscription().getId());
        response.setAddOnId(saved.getAddOns().getId());
        response.setAddOnName(saved.getAddOns().getName());
        response.setUnitsIncluded(saved.getUnitsIncluded());
        response.setUnitsUsed(saved.getUnitsUsed());
        response.setBillingCycleStart(saved.getBillingCycleStart());
        response.setBillingCycleEnd(saved.getBillingCycleEnd());

        return response;
    }

    @Override
    public List<SubscriptionAddOnResponse> getSubscriptionAddOns(Long subscriptionId) {

        List<SubscriptionAddOns> list =
                subscriptionAddOnRepository.findBySubscriptionId(subscriptionId);

        return list.stream().map(a -> {
            SubscriptionAddOnResponse res = new SubscriptionAddOnResponse();
            res.setId(a.getId());
            res.setSubscriptionId(a.getSubscription().getId());
            res.setAddOnId(a.getAddOns().getId());
            res.setAddOnName(a.getAddOns().getName());
            res.setUnitsIncluded(a.getUnitsIncluded());
            res.setUnitsUsed(a.getUnitsUsed());
            res.setBillingCycleStart(a.getBillingCycleStart());
            res.setBillingCycleEnd(a.getBillingCycleEnd());
            return res;
        }).toList();
    }

    @Override
    public AddOnBillingResponse calculateCurrentCycleCharges(Long subscriptionId) {

        List<SubscriptionAddOns> addons =
                subscriptionAddOnRepository.findBySubscriptionId(subscriptionId);

        List<AddOnBillingItem> billingItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        LocalDate today = LocalDate.now();
        BigDecimal amount=BigDecimal.ZERO;

        for (SubscriptionAddOns subAddon : addons) {

            if (today.isBefore(subAddon.getBillingCycleStart())
                    || today.isAfter(subAddon.getBillingCycleEnd())) {
                continue;
            }

            int totalUsage = subAddon.getUnitsUsed();
            int unitsIncluded = subAddon.getUnitsIncluded();

            int billableUnits = Math.max(0, totalUsage - unitsIncluded);

            amount = subAddon.getAddOns()
                    .getUnitPrice()
                    .multiply(BigDecimal.valueOf(billableUnits));

            total = total.add(amount);

            billingItems.add(new AddOnBillingItem(
                    subAddon.getAddOns().getName(),
                    totalUsage,
                    unitsIncluded,
                    billableUnits,
                    subAddon.getAddOns().getUnitPrice(),
                    total
            ));
        }

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        BigDecimal grandTotal = subscription.getFinalPrice().add(total);


        AddOnBillingResponse add=new AddOnBillingResponse();
        add.setTotalAddOnCharge(amount);
        add.setBillingItem(billingItems);
        add.setGrandTotal( grandTotal);

        return add;
    }
}
