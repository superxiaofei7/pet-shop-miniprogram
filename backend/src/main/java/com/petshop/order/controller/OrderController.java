package com.petshop.order.controller;

import com.petshop.common.api.PageResult;
import com.petshop.common.api.Result;
import com.petshop.order.dto.OrderSubmitRequest;
import com.petshop.order.dto.PayRequest;
import com.petshop.order.dto.ReviewRequest;
import com.petshop.order.entity.Order;
import com.petshop.order.entity.OrderLog;
import com.petshop.order.entity.Shipment;
import com.petshop.order.service.OrderService;
import com.petshop.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/submit")
    public Result<Order> submit(@Valid @RequestBody OrderSubmitRequest request) {
        return Result.ok("下单成功", orderService.submit(SecurityUtils.userId(), request));
    }

    @GetMapping("/list")
    public Result<PageResult<Order>> list(@RequestParam(required = false) Integer status,
                                          @RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(orderService.page(SecurityUtils.userId(), status, page, size));
    }

    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(SecurityUtils.userId(), id));
    }

    @PostMapping("/{id}/pay")
    public Result<Map<String, Object>> pay(@PathVariable Long id, @RequestBody(required = false) PayRequest request) {
        return Result.ok(orderService.pay(SecurityUtils.userId(), id, request == null ? new PayRequest() : request));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(SecurityUtils.userId(), id);
        return Result.ok();
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(SecurityUtils.userId(), id);
        return Result.ok();
    }

    @GetMapping("/{id}/logistics")
    public Result<Shipment> logistics(@PathVariable Long id) {
        return Result.ok(orderService.logistics(SecurityUtils.userId(), id));
    }

    @GetMapping("/{id}/logs")
    public Result<List<OrderLog>> logs(@PathVariable Long id) {
        orderService.detail(SecurityUtils.userId(), id);
        return Result.ok(orderService.logs(id));
    }

    @PostMapping("/{id}/review")
    public Result<Void> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        orderService.review(SecurityUtils.userId(), id, request);
        return Result.ok();
    }
}
