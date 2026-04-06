package com.ashutosh.subscription.service;

import com.ashutosh.subscription.entity.User;

import java.time.LocalDate;

public interface NotificationService {

    void sendDunningNotification(User user, int attempts, int max, LocalDate nextRetry);
    void sendExpirationNotification(User user);

}
