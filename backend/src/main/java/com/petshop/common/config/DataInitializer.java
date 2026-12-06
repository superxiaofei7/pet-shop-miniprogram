package com.petshop.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.user.entity.Admin;
import com.petshop.user.entity.User;
import com.petshop.user.mapper.AdminMapper;
import com.petshop.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 初始化演示账号（首次启动时执行）。
 *
 * <p>用户：petuser / 123456　　管理员：admin / admin123</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()) == 0) {
            User user = new User();
            user.setUsername("petuser");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setNickname("奶糖妈妈");
            user.setPhone("13800138000");
            user.setGender(2);
            user.setMemberLevel(2);
            user.setGrowth(1280);
            user.setPoints(1280);
            user.setPetInfo("英短蓝白 · 奶糖 · 2岁 · 4.2kg");
            user.setStatus(1);
            user.setDeleted(0);
            userMapper.insert(user);
            log.info("已创建演示用户 petuser / 123456");
        }
        if (adminMapper.selectCount(new LambdaQueryWrapper<Admin>()) == 0) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNickname("超级管理员");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            admin.setDeleted(0);
            adminMapper.insert(admin);
            log.info("已创建演示管理员 admin / admin123");
        }
    }
}
