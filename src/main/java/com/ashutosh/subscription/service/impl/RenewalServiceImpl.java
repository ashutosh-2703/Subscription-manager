package com.ashutosh.subscription.service.impl;

import com.ashutosh.subscription.config.DunningConfig;
import com.ashutosh.subscription.entity.DunningLog;
import com.ashutosh.subscription.entity.Payment;
import com.ashutosh.subscription.entity.Subscription;
import com.ashutosh.subscription.enums.PaymentMethod;
import com.ashutosh.subscription.enums.PaymentStatus;
import com.ashutosh.subscription.enums.PaymentType;
import com.ashutosh.subscription.enums.SubscriptionStatus;
import com.ashutosh.subscription.exception.PaymentFailedException;
import com.ashutosh.subscription.repository.DunningLogRepository;
import com.ashutosh.subscription.repository.PaymentRepository;
import com.ashutosh.subscription.repository.SubscriptionRepository;
import com.ashutosh.subscription.service.NotificationService;
import com.ashutosh.subscription.service.PaymentService;
import com.ashutosh.subscription.service.RenewalService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class RenewalServiceImpl implements RenewalService {

    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DunningConfig config;
    private final DunningLogRepository dunningLogRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional(noRollbackFor = PaymentFailedException.class)
    public void processRenewal(Subscription subscription) {

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE){
            return;
        }

        boolean alreadyRenewed = paymentRepository.existsBySubscriptionIdAndPaymentTypeAndPaymentDate(subscription.getId(), PaymentType.RENEWAL, LocalDate.now());

        if(alreadyRenewed){
            return;
        }

        BigDecimal amount = subscription.getPlan().getPrice();

        try{
            Payment payment = paymentService.processPayment(subscription.getId(), amount, PaymentMethod.CARD,PaymentType.RENEWAL);

            LocalDate baseDate = subscription.getEndDate().isAfter(LocalDate.now())
                    ? subscription.getEndDate()
                    : LocalDate.now();

            subscription.setEndDate(
                    baseDate.plusDays(subscription.getPlan().getDuration_days())
            );

            subscription.setStatus(SubscriptionStatus.ACTIVE);
            subscription.setRenewalAttempts(0);
            subscription.setNextRetryDate(null);

            subscriptionRepository.save(subscription);

        }
        catch (Exception e){

            subscription.setStatus(SubscriptionStatus.GRACE);
            subscription.setGraceEndDate(LocalDate.now().plusDays(config.getGracePeriodDays()));

            subscription.setRenewalAttempts(1);

            int firstInterval = config.getRetryIntervalsHours().get(0);

            LocalDate nextRetry = LocalDate.now().plusDays(firstInterval / 24);
            subscription.setNextRetryDate(nextRetry);

            DunningLog log = new DunningLog();

            log.setSubscription(subscription);
            log.setAttemptNumber(1);
            log.setAttemptedAt(LocalDateTime.now());
            log.setStatus(PaymentStatus.FAILED);
            log.setFailureReason(e.getMessage());
            log.setNextRetryDate(nextRetry);

            dunningLogRepository.save(log);

            notificationService.sendDunningNotification(subscription.getUser(),1,config.getMaxRetries(),nextRetry);

            subscriptionRepository.save(subscription);

        }

    }
}
