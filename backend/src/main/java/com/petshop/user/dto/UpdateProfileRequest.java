package com.petshop.user.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequest {

    private String nickname;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String petInfo;
    private String email;
}
