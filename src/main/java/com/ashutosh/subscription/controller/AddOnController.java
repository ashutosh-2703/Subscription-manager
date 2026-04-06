package com.ashutosh.subscription.controller;

import com.ashutosh.subscription.DTO.AddOnRequest;
import com.ashutosh.subscription.entity.AddOns;
import com.ashutosh.subscription.service.AddOnService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/add-ons")
@RequiredArgsConstructor
public class AddOnController {

    @Autowired
    AddOnService addOnService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public AddOns create(@RequestBody AddOnRequest request){
        return addOnService.createAddOn(request);
    }

    @GetMapping
    public List<AddOns> list(){
        return addOnService.getActiveAddOns();
    }
}
