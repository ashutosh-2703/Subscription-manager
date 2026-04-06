package com.ashutosh.subscription.DTO;

import com.ashutosh.subscription.enums.PaymentMethod;
import lombok.Data;

@Data
public class ChangePlanRequest {

    private Long newPlanId;
    private PaymentMethod method;
}