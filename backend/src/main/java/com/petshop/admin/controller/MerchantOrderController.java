package com.petshop.admin.controller;

import com.petshop.common.api.PageResult;
import com.petshop.common.api.Result;
import com.petshop.order.entity.Order;
import com.petshop.order.service.OrderService;
import com.petshop.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.petshop.admin.dto.ShipRequest;

@RestController
@RequestMapping("/api/merchant/v1/order")
@RequiredArgsConstructor
public class MerchantOrderController {

    private final OrderService orderService;

    @GetMapping("/list")
    public Result<PageResult<Order>> list(@RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(orderService.merchantPage(
                SecurityUtils.merchantStoreId(), status, keyword, page, size));
    }

    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return Result.ok(orderService.merchantDetail(SecurityUtils.merchantStoreId(), id));
    }

    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id, @Valid @RequestBody ShipRequest request) {
        orderService.merchantShip(SecurityUtils.merchantStoreId(), id,
                request.getCompany(), request.getTrackingNo());
        return Result.ok("发货成功", null);
    }
}
