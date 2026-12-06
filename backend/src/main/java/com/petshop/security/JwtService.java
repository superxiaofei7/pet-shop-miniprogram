package com.petshop.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * JWT 签发与解析。
 */
@Service
public class JwtService {

    private final Key key;
    private final long expireMillis;

    public JwtService(@Value("${petshop.jwt.secret}") String secret,
                      @Value("${petshop.jwt.expire-hours:24}") long expireHours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireHours * 60 * 60 * 1000;
    }

    public String generate(Long userId, String username, String nickname, String role) {
        return generate(userId, username, nickname, role, null);
    }

    public String generate(Long userId, String username, String nickname, String role, Long storeId) {
        Date now = new Date();
        var builder = Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("nickname", nickname)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expireMillis));
        if (storeId != null) {
            builder.claim("storeId", storeId);
        }
        return builder.signWith(key, SignatureAlgorithm.HS256).compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public long getExpireSeconds() {
        return expireMillis / 1000;
    }
}
