package com.ashutosh.subscription.unit;

import com.ashutosh.subscription.config.DunningConfig;
import com.ashutosh.subscription.entity.DunningLog;
import com.ashutosh.subscription.entity.Payment;
import com.ashutosh.subscription.entity.Plan;
import com.ashutosh.subscription.entity.Subscription;
import com.ashutosh.subscription.enums.PaymentStatus;
import com.ashutosh.subscription.enums.SubscriptionStatus;
import com.ashutosh.subscription.repository.DunningLogRepository;
import com.ashutosh.subscription.repository.PaymentRepository;
import com.ashutosh.subscription.repository.SubscriptionRepository;
import com.ashutosh.subscription.service.NotificationService;
import com.ashutosh.subscription.service.PaymentService;
import com.ashutosh.subscription.service.impl.RenewalServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenewalServiceImplTest {

    @Mock
    PaymentService paymentService;
    @Mock
    PaymentRepository paymentRepository;
    @Mock
    SubscriptionRepository subscriptionRepository;
    @Mock
    DunningConfig config;
    @Mock
    DunningLogRepository dunningLogRepository;
    @Mock
    NotificationService notificationService;

    @InjectMocks
    RenewalServiceImpl renewalService;

    @Test
    void shouldSkipIfSubscriptionNotActive() {

        Subscription sub = new Subscription();
        sub.setStatus(SubscriptionStatus.GRACE);

        renewalService.processRenewal(sub);


        verifyNoInteractions(paymentService); //no interaction
        verifyNoInteractions(subscriptionRepository);
    }

    @Test
    void shouldRenewSuccessfully() {

        Subscription sub = buildActiveSubscription();

        when(paymentRepository.existsBySubscriptionIdAndPaymentTypeAndPaymentDate(
                anyLong(), any(), any()
        )).thenReturn(false);

        when(paymentService.processPayment(
                anyLong(), any(), any(), any()
        )).thenReturn(new Payment());

        renewalService.processRenewal(sub);

        assertEquals(SubscriptionStatus.ACTIVE, sub.getStatus());
        verify(subscriptionRepository).save(sub);
        verifyNoInteractions(dunningLogRepository);
    }

    @Test
    void shouldExtendEndDateOnSuccess() {

        Subscription sub = buildActiveSubscription();
        LocalDate originalEnd = sub.getEndDate();

        when(paymentRepository.existsBySubscriptionIdAndPaymentTypeAndPaymentDate(
                anyLong(), any(), any()
        )).thenReturn(false);

        when(paymentService.processPayment(
                anyLong(), any(), any(), any()
        )).thenReturn(new Payment());

        renewalService.processRenewal(sub);

        assertEquals(
                originalEnd.plusDays(sub.getPlan().getDuration_days()),
                sub.getEndDate()
        );
    }

    @Test
    void shouldCreateCorrectDunningLog() {

        Subscription sub = buildActiveSubscription();

        when(paymentRepository.existsBySubscriptionIdAndPaymentTypeAndPaymentDate(
                anyLong(), any(), any()
        )).thenReturn(false);

        when(paymentService.processPayment(
                anyLong(), any(), any(), any()
        )).thenThrow(new RuntimeException("Fail"));

        when(config.getGracePeriodDays()).thenReturn(3);
        when(config.getRetryIntervalsHours()).thenReturn(List.of(24));
        when(config.getMaxRetries()).thenReturn(3);

        renewalService.processRenewal(sub);

        ArgumentCaptor<DunningLog> captor =
                ArgumentCaptor.forClass(DunningLog.class);

        verify(dunningLogRepository).save(captor.capture());

        DunningLog log = captor.getValue();

        assertEquals(1, log.getAttemptNumber());
        assertEquals(PaymentStatus.FAILED, log.getStatus());
    }
    private Subscription buildActiveSubscription() {

        Plan plan = new Plan();
        plan.setPrice(BigDecimal.valueOf(1000));
        plan.setDuration_days(30);

        Subscription sub = new Subscription();
        sub.setId(1L);
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setEndDate(LocalDate.now());
        sub.setPlan(plan);

        return sub;
    }
}