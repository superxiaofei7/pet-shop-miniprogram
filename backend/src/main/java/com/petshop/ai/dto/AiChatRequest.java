package com.petshop.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AiChatRequest {

    @NotBlank(message = "请输入您的问题")
    @Size(max = 500, message = "问题长度不能超过 500 字")
    private String message;

    private String sessionId;
}
