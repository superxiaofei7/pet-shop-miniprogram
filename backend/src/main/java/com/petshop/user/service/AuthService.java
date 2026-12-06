package com.petshop.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.common.exception.BusinessException;
import com.petshop.security.JwtService;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.StoreMapper;
import com.petshop.user.dto.AuthResponse;
import com.petshop.user.dto.LoginRequest;
import com.petshop.user.dto.RegisterRequest;
import com.petshop.user.dto.UserVO;
import com.petshop.user.entity.Admin;
import com.petshop.user.entity.User;
import com.petshop.user.mapper.AdminMapper;
import com.petshop.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户 / 管理员认证服务。
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StoreMapper storeMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已被注册");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setPhone(request.getPhone());
        user.setGender(0);
        user.setMemberLevel(1);
        user.setGrowth(0);
        user.setPoints(100);
        user.setStatus(1);
        user.setDeleted(0);
        userMapper.insert(user);
        return issue(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系客服");
        }
        return issue(user);
    }

    public AuthResponse adminLogin(LoginRequest request) {
        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, request.getUsername()));
        if (admin == null || !passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new BusinessException("管理员账号或密码错误");
        }
        if (admin.getStatus() == null || admin.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        if (!"ADMIN".equals(admin.getRole())) {
            throw new BusinessException("该账号不是平台管理员账号");
        }
        String token = jwtService.generate(admin.getId(), admin.getUsername(), admin.getNickname(), "ADMIN");
        return new AuthResponse(token, jwtService.getExpireSeconds(), null, "ADMIN");
    }

    public AuthResponse merchantLogin(LoginRequest request) {
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        Admin merchant = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .apply("LOWER(username) = LOWER({0})", username));
        if (merchant == null || !passwordEncoder.matches(request.getPassword(), merchant.getPassword())) {
            throw new BusinessException("商家账号或密码错误");
        }
        if (merchant.getStatus() == null || merchant.getStatus() != 1
                || !"MERCHANT".equals(merchant.getRole())) {
            throw new BusinessException("商家账号已停用或无效");
        }
        if (merchant.getStoreId() == null) {
            throw new BusinessException("商家账号尚未绑定门店");
        }
        Store store = storeMapper.selectById(merchant.getStoreId());
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("所属门店不存在或已停业");
        }
        String token = jwtService.generate(merchant.getId(), merchant.getUsername(),
                merchant.getNickname(), "MERCHANT", merchant.getStoreId());
        return new AuthResponse(token, jwtService.getExpireSeconds(), null, "MERCHANT");
    }

    public UserVO currentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return UserVO.from(user);
    }

    private AuthResponse issue(User user) {
        String token = jwtService.generate(user.getId(), user.getUsername(), user.getNickname(), "USER");
        return new AuthResponse(token, jwtService.getExpireSeconds(), UserVO.from(user), "USER");
    }
}
