package com.petshop.marketing.controller;

import com.petshop.common.api.Result;
import com.petshop.marketing.entity.CouponTemplate;
import com.petshop.marketing.entity.UserCoupon;
import com.petshop.marketing.service.CouponService;
import com.petshop.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/available")
    public Result<List<CouponTemplate>> available() {
        return Result.ok(couponService.available());
    }

    @GetMapping("/mine")
    public Result<List<UserCoupon>> mine() {
        return Result.ok(couponService.mine(SecurityUtils.userId()));
    }

    @PostMapping("/{templateId}/claim")
    public Result<UserCoupon> claim(@PathVariable Long templateId) {
        return Result.ok("领取成功", couponService.claim(SecurityUtils.userId(), templateId));
    }
}
