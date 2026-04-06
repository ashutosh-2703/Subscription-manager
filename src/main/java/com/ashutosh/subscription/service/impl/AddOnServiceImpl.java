package com.ashutosh.subscription.service.impl;

import com.ashutosh.subscription.DTO.AddOnRequest;
import com.ashutosh.subscription.entity.AddOns;
import com.ashutosh.subscription.exception.ResourceNotFoundException;
import com.ashutosh.subscription.repository.AddOnRepository;
import com.ashutosh.subscription.service.AddOnService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddOnServiceImpl implements AddOnService {

    private final AddOnRepository addOnRepository;

    @Override
    public AddOns createAddOn(AddOnRequest request) {

        AddOns addOns = new AddOns();

        addOns.setName(request.getName());
        addOns.setDescription(request.getDescription());
        addOns.setUnitName(request.getUnitName());
        addOns.setUnitPrice(request.getUnitPrice());

        return addOnRepository.save(addOns);

    }


    @Override
    @Transactional(readOnly = true)
    public List<AddOns> getActiveAddOns() {
        return addOnRepository.findByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public AddOns getById(Long id) {
        return addOnRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Add-on not found"));
    }
}
