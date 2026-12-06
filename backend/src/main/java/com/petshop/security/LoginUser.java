package com.petshop.security;

/**
 * 登录主体，放入 Spring Security 上下文。
 */
public record LoginUser(Long id, String username, String nickname, String role, Long storeId) {

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isMerchant() {
        return "MERCHANT".equals(role);
    }
}
