package com.ashutosh.subscription.controller;

import com.ashutosh.subscription.scheduler.RenewalScheduler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RenewalDebugController {

    private final RenewalScheduler renewalScheduler;

    @PostMapping("/run")
    public String runNow(){
        renewalScheduler.runRenewals();
        return "Renewal job executed";
    }
}
