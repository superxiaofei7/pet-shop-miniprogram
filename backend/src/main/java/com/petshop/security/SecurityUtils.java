package com.petshop.security;

import com.petshop.common.api.ResultCode;
import com.petshop.common.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser user) {
            return user;
        }
        return null;
    }

    public static LoginUser current() {
        LoginUser user = currentOrNull();
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }

    public static Long userId() {
        return current().id();
    }

    public static Long customerIdOrNull() {
        LoginUser user = currentOrNull();
        return user != null && "USER".equals(user.role()) ? user.id() : null;
    }

    public static Long merchantStoreId() {
        LoginUser user = current();
        if (!user.isMerchant() || user.storeId() == null) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return user.storeId();
    }
}
