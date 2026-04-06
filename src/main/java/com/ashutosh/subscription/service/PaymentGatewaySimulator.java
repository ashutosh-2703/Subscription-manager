package com.ashutosh.subscription.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class PaymentGatewaySimulator {
    public boolean process(BigDecimal amount){
        Random random = new Random();
        return random.nextDouble() < 0.7;
    }
}
