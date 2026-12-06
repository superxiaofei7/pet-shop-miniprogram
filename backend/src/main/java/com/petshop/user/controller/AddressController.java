package com.petshop.user.controller;

import com.petshop.common.api.Result;
import com.petshop.security.SecurityUtils;
import com.petshop.user.dto.AddressRequest;
import com.petshop.user.entity.Address;
import com.petshop.user.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/list")
    public Result<List<Address>> list() {
        return Result.ok(addressService.list(SecurityUtils.userId()));
    }

    @PostMapping
    public Result<Address> create(@Valid @RequestBody AddressRequest request) {
        return Result.ok(addressService.create(SecurityUtils.userId(), request));
    }

    @PutMapping("/{id}")
    public Result<Address> update(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return Result.ok(addressService.update(SecurityUtils.userId(), id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(SecurityUtils.userId(), id);
        return Result.ok();
    }
}
