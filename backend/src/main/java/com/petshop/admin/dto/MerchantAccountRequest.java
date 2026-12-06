package com.petshop.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MerchantAccountRequest {

    @NotBlank(message = "商家账号不能为空")
    @Size(min = 3, max = 50, message = "账号长度需为 3-50 位")
    private String username;

    @NotBlank(message = "初始密码不能为空")
    @Size(min = 8, max = 72, message = "初始密码长度需为 8-72 位")
    private String password;

    @NotBlank(message = "商家名称不能为空")
    @Size(max = 50, message = "商家名称不能超过 50 个字符")
    private String nickname;

    @NotNull(message = "请选择绑定门店")
    private Long storeId;
}
