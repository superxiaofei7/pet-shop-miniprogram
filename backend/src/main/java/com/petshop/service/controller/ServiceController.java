package com.petshop.service.controller;

import com.petshop.common.api.Result;
import com.petshop.service.dto.AppointmentRequest;
import com.petshop.service.dto.ServiceDetailVO;
import com.petshop.service.entity.Appointment;
import com.petshop.service.entity.ServiceItem;
import com.petshop.service.entity.Staff;
import com.petshop.service.entity.Store;
import com.petshop.service.service.StoreService;
import com.petshop.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ServiceController {

    private final StoreService storeService;

    @GetMapping("/service/list")
    public Result<List<ServiceItem>> list(@RequestParam(required = false) String category) {
        return Result.ok(storeService.list(category));
    }

    @GetMapping("/service/{id}")
    public Result<ServiceDetailVO> detail(@PathVariable Long id) {
        return Result.ok(storeService.detail(id));
    }

    @GetMapping("/service/{id}/slots")
    public Result<List<Map<String, Object>>> slots(@PathVariable Long id,
                                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                                   @RequestParam(required = false) Long storeId) {
        return Result.ok(storeService.slots(id, date, storeId));
    }

    @GetMapping("/store/list")
    public Result<List<Store>> stores() {
        return Result.ok(storeService.stores());
    }

    @GetMapping("/store/{id}/staff")
    public Result<List<Staff>> staff(@PathVariable Long id) {
        return Result.ok(storeService.staff(id));
    }

    @PostMapping("/appointment")
    public Result<Appointment> create(@Valid @RequestBody AppointmentRequest request) {
        return Result.ok("预约成功", storeService.create(SecurityUtils.userId(), request));
    }

    @GetMapping("/appointment/list")
    public Result<List<Appointment>> list() {
        return Result.ok(storeService.list(SecurityUtils.userId()));
    }

    @PutMapping("/appointment/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        storeService.cancel(SecurityUtils.userId(), id);
        return Result.ok();
    }
}
