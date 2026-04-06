package com.ashutosh.subscription.service;

import com.ashutosh.subscription.entity.Subscription;

public interface RenewalService {
    void processRenewal(Subscription subscription);
}
