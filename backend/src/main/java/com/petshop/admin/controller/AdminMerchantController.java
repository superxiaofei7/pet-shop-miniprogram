package com.petshop.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.admin.dto.MerchantAccountRequest;
import com.petshop.admin.dto.MerchantAccountView;
import com.petshop.common.api.Result;
import com.petshop.common.exception.BusinessException;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.StoreMapper;
import com.petshop.user.entity.Admin;
import com.petshop.user.mapper.AdminMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/v1/merchants")
@RequiredArgsConstructor
public class AdminMerchantController {

    private final AdminMapper adminMapper;
    private final StoreMapper storeMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public Result<List<MerchantAccountView>> list() {
        List<Admin> merchants = adminMapper.selectList(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getRole, "MERCHANT")
                .orderByAsc(Admin::getId));
        return Result.ok(merchants.stream().map(MerchantAccountView::from).toList());
    }

    @PostMapping
    @Transactional
    public Result<MerchantAccountView> create(@Valid @RequestBody MerchantAccountRequest request) {
        String username = request.getUsername().trim();
        Long duplicate = adminMapper.selectCount(new LambdaQueryWrapper<Admin>()
                .apply("LOWER(username) = LOWER({0})", username));
        if (duplicate != null && duplicate > 0) {
            throw new BusinessException("管理员或商家账号已存在");
        }

        Store store = storeMapper.selectById(request.getStoreId());
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("所选门店不存在或已停用");
        }

        Admin merchant = new Admin();
        merchant.setUsername(username);
        merchant.setPassword(passwordEncoder.encode(request.getPassword()));
        merchant.setNickname(request.getNickname().trim());
        merchant.setRole("MERCHANT");
        merchant.setStoreId(store.getId());
        merchant.setStatus(1);
        merchant.setDeleted(0);
        adminMapper.insert(merchant);
        return Result.ok("商家账号创建成功", MerchantAccountView.from(merchant));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("商家状态无效");
        }
        Admin merchant = getMerchant(id);
        merchant.setStatus(status);
        adminMapper.updateById(merchant);
        return Result.ok();
    }

    @PutMapping("/{id}/store")
    public Result<Void> store(@PathVariable Long id, @RequestParam Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("门店不存在或已停用");
        }
        Admin merchant = getMerchant(id);
        merchant.setStoreId(storeId);
        adminMapper.updateById(merchant);
        return Result.ok();
    }

    private Admin getMerchant(Long id) {
        Admin merchant = adminMapper.selectById(id);
        if (merchant == null || !"MERCHANT".equals(merchant.getRole())) {
            throw new BusinessException("商家账号不存在");
        }
        return merchant;
    }
}
