package com.ashutosh.subscription.service;

import com.ashutosh.subscription.DTO.CouponRequest;
import com.ashutosh.subscription.DTO.CouponResponse;

import java.util.List;
public interface CouponService {

    CouponResponse saveCouponData(CouponRequest request);
    List<CouponResponse> getAllCoupons();
    CouponResponse  getCouponsById(Long id);


}
