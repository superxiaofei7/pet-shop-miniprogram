package com.petshop.admin.dto;

import com.petshop.user.entity.Admin;

public record MerchantAccountView(Long id, String username, String nickname, Long storeId, Integer status) {

    public static MerchantAccountView from(Admin admin) {
        return new MerchantAccountView(
                admin.getId(), admin.getUsername(), admin.getNickname(), admin.getStoreId(), admin.getStatus());
    }
}
