package com.petshop.admin.controller;

import com.petshop.common.api.Result;
import com.petshop.service.entity.Appointment;
import com.petshop.service.service.StoreService;
import com.petshop.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/merchant/v1/appointment")
@RequiredArgsConstructor
public class MerchantAppointmentController {

    private final StoreService storeService;

    @GetMapping("/list")
    public Result<List<Appointment>> list(@RequestParam(required = false) Integer status) {
        return Result.ok(storeService.merchantList(SecurityUtils.merchantStoreId(), status));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        storeService.updateMerchantStatus(SecurityUtils.merchantStoreId(), id, status);
        return Result.ok();
    }
}
