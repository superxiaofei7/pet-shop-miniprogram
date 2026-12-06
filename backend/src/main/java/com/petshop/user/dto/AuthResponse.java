package com.petshop.user.dto;

import lombok.Data;

@Data
public class AuthResponse {

    private String token;
    private long expiresIn;
    private UserVO user;
    private String role;

    public AuthResponse(String token, long expiresIn, UserVO user, String role) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.user = user;
        this.role = role;
    }
}
