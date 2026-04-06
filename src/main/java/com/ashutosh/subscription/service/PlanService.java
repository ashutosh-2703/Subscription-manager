package com.ashutosh.subscription.service;

import com.ashutosh.subscription.DTO.CreatePlanRequest;
import com.ashutosh.subscription.DTO.PlanResponse;
import com.ashutosh.subscription.DTO.UpdatePlanRequest;

import java.util.List;

public interface PlanService {

    PlanResponse savePlanData(CreatePlanRequest request);
    List<PlanResponse> getAllPlan();
    PlanResponse getPlansById(Long id);
    PlanResponse updatePlanById(Long id, UpdatePlanRequest request);


}
