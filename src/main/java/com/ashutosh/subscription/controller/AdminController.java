package com.ashutosh.subscription.controller;

import com.ashutosh.subscription.scheduler.DunningScheduler;
import com.ashutosh.subscription.scheduler.RenewalScheduler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final RenewalScheduler renewalScheduler;
    private final DunningScheduler dunningScheduler;

    @PostMapping("/trigger-renewal")
    public ResponseEntity<Map<String, String>> triggerRenewal() {
        renewalScheduler.runRenewals();
        return ResponseEntity.accepted().body(
                Map.of("message", "Renewal job started")
        );
    }
    @PostMapping("/trigger-dunning")
    public ResponseEntity<Map<String,String>> triggerDunning(){
        dunningScheduler.runDunning();
        return ResponseEntity.accepted().body(
                Map.of("message","Dunning job started")
        );
    }

}
