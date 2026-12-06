package com.petshop.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartAddRequest {

    @NotNull(message = "商品不能为空")
    private Long productId;
    private Long skuId;

    @Min(value = 1, message = "数量至少为 1")
    private Integer quantity = 1;
}
