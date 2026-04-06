package com.ashutosh.subscription.repository;

import com.ashutosh.subscription.entity.Coupon;
import com.ashutosh.subscription.entity.CouponUsage;
import com.ashutosh.subscription.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {

    long countByCouponAndUser(Coupon coupon, User user);

    Optional<CouponUsage> findByUserAndCoupon(User user, Coupon coupon);
}
