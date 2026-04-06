package com.ashutosh.subscription.scheduler;

import com.ashutosh.subscription.config.DunningConfig;
import com.ashutosh.subscription.entity.Subscription;
import com.ashutosh.subscription.enums.SubscriptionStatus;
import com.ashutosh.subscription.repository.DunningLogRepository;
import com.ashutosh.subscription.repository.SubscriptionRepository;
import com.ashutosh.subscription.service.DunningService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DunningScheduler {

    private final SubscriptionRepository subscriptionRepository;
    private final DunningService dunningService;
    private final DunningLogRepository dunningLogRepository;
    private final DunningConfig config;

    @Scheduled(fixedDelayString = "${dunning.scheduler.interval-ms}")
    public void runDunning(){

        List<Subscription> subscriptions =
                subscriptionRepository.findSubscriptionsForRetry(
                        SubscriptionStatus.GRACE,
                        LocalDate.now(),
                        config.getMaxRetries()
                );

        for (Subscription sub: subscriptions){
            dunningService.retryPayment(sub);
        }
    }
}
