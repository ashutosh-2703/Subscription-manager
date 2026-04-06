package com.ashutosh.subscription.scheduler;

import com.ashutosh.subscription.entity.Subscription;
import com.ashutosh.subscription.enums.SubscriptionStatus;
import com.ashutosh.subscription.repository.SubscriptionRepository;
import com.ashutosh.subscription.service.RenewalService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnProperty(name = "renewal.scheduler.enabled",havingValue = "true",matchIfMissing = true)
@RequiredArgsConstructor
public class RenewalScheduler {

    private final SubscriptionRepository subscriptionRepository;
    private final RenewalService renewalService;

    @Scheduled(fixedRateString = "${renewal.scheduler.interval-ms}")
    public void runRenewals(){
        List<Subscription> dueSubscription = subscriptionRepository.findDueSubscriptions(
                        SubscriptionStatus.ACTIVE,
                        LocalDate.now()
                );

        for (Subscription subscription:dueSubscription){
            renewalService.processRenewal(subscription);
        }

    }


}
