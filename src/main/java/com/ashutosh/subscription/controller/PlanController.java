package com.ashutosh.subscription.controller;


import com.ashutosh.subscription.DTO.CreatePlanRequest;
import com.ashutosh.subscription.DTO.PlanResponse;
import com.ashutosh.subscription.DTO.UpdatePlanRequest;
import com.ashutosh.subscription.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {


    private final PlanService planService;

    @PostMapping
    public ResponseEntity<?> addPlan(@Valid @RequestBody CreatePlanRequest request){
        PlanResponse response = planService.savePlanData(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PlanResponse>> getAllPlans(){
        return ResponseEntity.ok(planService.getAllPlan());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanResponse> getPlanById(@PathVariable("id") Long id){
        return ResponseEntity.ok(planService.getPlansById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlanResponse> updatePlan(@PathVariable Long id,@Valid @RequestBody UpdatePlanRequest request){

        return ResponseEntity.ok(planService.updatePlanById(id,request));

        }
    }
