package com.petshop.user.controller;

import com.petshop.common.api.Result;
import com.petshop.security.SecurityUtils;
import com.petshop.user.dto.AuthResponse;
import com.petshop.user.dto.LoginRequest;
import com.petshop.user.dto.RegisterRequest;
import com.petshop.user.dto.UserVO;
import com.petshop.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok("注册成功", authService.register(request));
    }

    @PostMapping("/login")
    public Result<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok("登录成功", authService.login(request));
    }

    @PostMapping("/admin/login")
    public Result<AuthResponse> adminLogin(@Valid @RequestBody LoginRequest request) {
        return Result.ok("登录成功", authService.adminLogin(request));
    }

    @PostMapping("/merchant/login")
    public Result<AuthResponse> merchantLogin(@Valid @RequestBody LoginRequest request) {
        return Result.ok("登录成功", authService.merchantLogin(request));
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.currentUser(SecurityUtils.userId()));
    }
}
