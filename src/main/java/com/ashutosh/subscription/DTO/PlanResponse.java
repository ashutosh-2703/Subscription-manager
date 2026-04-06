package com.ashutosh.subscription.DTO;

import com.ashutosh.subscription.enums.PlanType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlanResponse {
    private Long id;
    private String name;
    private BigDecimal price;
    private Integer durationDays;
    private String description;
    private PlanType tier;
    private Boolean active;
}
