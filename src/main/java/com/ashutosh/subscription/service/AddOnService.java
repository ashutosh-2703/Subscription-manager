package com.ashutosh.subscription.service;

import com.ashutosh.subscription.DTO.AddOnRequest;
import com.ashutosh.subscription.entity.AddOns;

import java.util.List;

public interface AddOnService {

    AddOns createAddOn(AddOnRequest request);
    List<AddOns>  getActiveAddOns();
    AddOns getById(Long id);
}
