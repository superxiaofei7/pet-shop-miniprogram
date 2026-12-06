package com.petshop.security;

import com.petshop.user.entity.User;
import com.petshop.user.entity.Admin;
import com.petshop.user.mapper.AdminMapper;
import com.petshop.user.mapper.UserMapper;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.StoreMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 解析 Authorization: Bearer &lt;token&gt;，写入 SecurityContext。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final StoreMapper storeMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(7);
            try {
                Claims claims = jwtService.parse(token);
                Long userId = Long.valueOf(claims.getSubject());
                String role = claims.get("role", String.class);
                if (!"USER".equals(role) && !"ADMIN".equals(role) && !"MERCHANT".equals(role)) {
                    throw new IllegalArgumentException("JWT 角色无效");
                }
                Long storeId = null;
                if ("USER".equals(role)) {
                    User user = userMapper.selectById(userId);
                    if (user == null || user.getStatus() == null || user.getStatus() != 1) {
                        throw new IllegalArgumentException("用户不存在或已禁用");
                    }
                } else {
                    Admin admin = adminMapper.selectById(userId);
                    if (admin == null || admin.getStatus() == null || admin.getStatus() != 1
                            || !role.equals(admin.getRole())) {
                        throw new IllegalArgumentException("管理员账号不存在或已禁用");
                    }
                    if ("MERCHANT".equals(role)) {
                        Object storeClaim = claims.get("storeId");
                        Long tokenStoreId = storeClaim instanceof Number number ? number.longValue() : null;
                        if (admin.getStoreId() == null || !admin.getStoreId().equals(tokenStoreId)) {
                            throw new IllegalArgumentException("商家门店授权已变更");
                        }
                        Store store = storeMapper.selectById(admin.getStoreId());
                        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
                            throw new IllegalArgumentException("商家所属门店已停用");
                        }
                        storeId = admin.getStoreId();
                    }
                }
                LoginUser principal = new LoginUser(
                        userId,
                        claims.get("username", String.class),
                        claims.get("nickname", String.class),
                        role,
                        storeId);
                var authentication = new UsernamePasswordAuthenticationToken(
                        principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                log.debug("JWT 解析失败: {}", e.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }
}
