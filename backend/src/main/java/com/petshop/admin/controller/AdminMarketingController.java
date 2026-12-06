package com.petshop.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.common.api.Result;
import com.petshop.marketing.entity.CouponTemplate;
import com.petshop.marketing.mapper.CouponTemplateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/v1/marketing")
@RequiredArgsConstructor
public class AdminMarketingController {

    private final CouponTemplateMapper couponTemplateMapper;

    @GetMapping("/coupons")
    public Result<List<CouponTemplate>> coupons() {
        return Result.ok(couponTemplateMapper.selectList(
                new LambdaQueryWrapper<CouponTemplate>().orderByDesc(CouponTemplate::getId)));
    }
}
