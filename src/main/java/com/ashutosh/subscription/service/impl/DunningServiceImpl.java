package com.ashutosh.subscription.service.impl;

import com.ashutosh.subscription.config.DunningConfig;
import com.ashutosh.subscription.entity.DunningLog;
import com.ashutosh.subscription.entity.Subscription;
import com.ashutosh.subscription.enums.PaymentMethod;
import com.ashutosh.subscription.enums.PaymentStatus;
import com.ashutosh.subscription.enums.PaymentType;
import com.ashutosh.subscription.enums.SubscriptionStatus;
import com.ashutosh.subscription.exception.PaymentFailedException;
import com.ashutosh.subscription.repository.DunningLogRepository;
import com.ashutosh.subscription.repository.PaymentRepository;
import com.ashutosh.subscription.repository.SubscriptionRepository;
import com.ashutosh.subscription.service.DunningService;
import com.ashutosh.subscription.service.NotificationService;
import com.ashutosh.subscription.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(noRollbackFor = PaymentFailedException.class)
@RequiredArgsConstructor
public class DunningServiceImpl implements DunningService {

    private final PaymentService paymentService;
    private final NotificationService notificationService;
    private final SubscriptionRepository subscriptionRepository;
    private final DunningLogRepository dunningLogRepository;
    private final DunningConfig config;
    private final PaymentRepository paymentRepository;

    @Override
    public void retryPayment(Subscription subscription) {

        boolean alreadyRenewed =
                paymentRepository.existsBySubscriptionIdAndPaymentTypeAndPaymentDate(
                        subscription.getId(),
                        PaymentType.RENEWAL,
                        LocalDate.now()
                );

        if (alreadyRenewed) {
            return;
        }

        if (subscription.getStatus() != SubscriptionStatus.GRACE){
            return;
        }

        if (subscription.getRenewalAttempts() >= config.getMaxRetries()) {
            return;
        }

        int currentAttempts = subscription.getRenewalAttempts();

        if(LocalDate.now().isAfter(subscription.getGraceEndDate())){
            expire(subscription);
            return;
        }

        try {

            paymentService.processPayment(subscription.getId(),subscription.getPlan().getPrice(), PaymentMethod.CARD, PaymentType.RENEWAL);

            subscription.setStatus(SubscriptionStatus.ACTIVE);
            LocalDate baseDate = subscription.getEndDate().isAfter(LocalDate.now())
                    ? subscription.getEndDate()
                    : LocalDate.now();

            subscription.setEndDate(
                    baseDate.plusDays(subscription.getPlan().getDuration_days())
            );
            subscription.setRenewalAttempts(0);
            subscription.setGraceEndDate(null);
            subscription.setNextRetryDate(null);

            createLog(subscription, currentAttempts+1,PaymentStatus.SUCCESS,null,null);
        }
        catch (Exception ex){

            int newAttempt = currentAttempts + 1;

            if (newAttempt >= config.getMaxRetries()){
                subscription.setRenewalAttempts(newAttempt);
                subscriptionRepository.save(subscription);
                expire(subscription);

                createLog(subscription, newAttempt,
                        PaymentStatus.FAILED,
                        ex.getMessage(),
                        null);
                return;
            }

            int interval = config.getRetryIntervalsHours().get(newAttempt - 1);

            LocalDate nextRetryDate =
                    LocalDate.now().plusDays(interval / 24);

            subscription.setRenewalAttempts(newAttempt);
            subscription.setNextRetryDate(nextRetryDate);

            subscriptionRepository.save(subscription);

            createLog(subscription,
                    newAttempt,
                    PaymentStatus.FAILED,
                    ex.getMessage(),
                    nextRetryDate);

            notificationService.sendDunningNotification(
                    subscription.getUser(),
                    newAttempt,
                    config.getMaxRetries(),
                    nextRetryDate
            );
        }
    }

    @Override
    public void expire(Subscription subscription) {
        subscription.setStatus(SubscriptionStatus.EXPIRED);
        subscription.setNextRetryDate(null);
        notificationService.sendExpirationNotification(subscription.getUser());
        subscriptionRepository.save(subscription);
    }

    @Override
    public void createLog(Subscription subscription, int attempt, PaymentStatus status, String reason, LocalDate nextRetry) {

        DunningLog log = new DunningLog();
        log.setSubscription(subscription);
        log.setAttemptNumber(attempt);
        log.setStatus(status);
        log.setAttemptedAt(LocalDateTime.now());
        log.setFailureReason(reason);
        log.setNextRetryDate(nextRetry);

        dunningLogRepository.save(log);
    }
}
