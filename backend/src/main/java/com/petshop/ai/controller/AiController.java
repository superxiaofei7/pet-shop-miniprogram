package com.petshop.ai.controller;

import com.petshop.ai.dto.AiChatRequest;
import com.petshop.ai.dto.AiChatResponse;
import com.petshop.ai.service.AiService;
import com.petshop.common.api.Result;
import com.petshop.product.dto.ProductVO;
import com.petshop.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/chat")
    public Result<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        return Result.ok(aiService.chat(SecurityUtils.customerIdOrNull(), request));
    }

    @GetMapping("/suggestions")
    public Result<List<String>> suggestions() {
        return Result.ok(aiService.suggestions());
    }

    @GetMapping("/recommend")
    public Result<List<ProductVO>> recommend(@RequestParam(defaultValue = "6") int limit) {
        return Result.ok(aiService.recommend(SecurityUtils.customerIdOrNull(), limit));
    }
}
