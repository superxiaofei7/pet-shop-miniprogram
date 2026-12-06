package com.petshop.cart.controller;

import com.petshop.cart.dto.CartAddRequest;
import com.petshop.cart.dto.CartUpdateRequest;
import com.petshop.cart.entity.CartItem;
import com.petshop.cart.service.CartService;
import com.petshop.common.api.Result;
import com.petshop.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    public Result<List<CartItem>> list() {
        return Result.ok(cartService.list(SecurityUtils.userId()));
    }

    @GetMapping("/count")
    public Result<Integer> count() {
        return Result.ok(cartService.count(SecurityUtils.userId()));
    }

    @PostMapping("/add")
    public Result<Integer> add(@Valid @RequestBody CartAddRequest request) {
        return Result.ok(cartService.add(SecurityUtils.userId(), request));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CartUpdateRequest request) {
        cartService.update(SecurityUtils.userId(), id, request);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.delete(SecurityUtils.userId(), id);
        return Result.ok();
    }

    @PutMapping("/check-all")
    public Result<Void> checkAll(@RequestParam boolean checked) {
        cartService.checkAll(SecurityUtils.userId(), checked);
        return Result.ok();
    }
}
