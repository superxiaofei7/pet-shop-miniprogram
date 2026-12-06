package com.petshop.user.controller;

import com.petshop.common.api.Result;
import com.petshop.order.entity.PointsLog;
import com.petshop.security.SecurityUtils;
import com.petshop.user.dto.UpdateProfileRequest;
import com.petshop.user.dto.UserVO;
import com.petshop.user.entity.MemberLevel;
import com.petshop.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.ok(userService.profile(SecurityUtils.userId()));
    }

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody UpdateProfileRequest request) {
        return Result.ok(userService.updateProfile(SecurityUtils.userId(), request));
    }

    @GetMapping("/points")
    public Result<List<PointsLog>> points() {
        return Result.ok(userService.pointsLogs(SecurityUtils.userId()));
    }

    @GetMapping("/member-levels")
    public Result<List<MemberLevel>> memberLevels() {
        return Result.ok(userService.memberLevels());
    }
}
