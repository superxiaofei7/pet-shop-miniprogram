package com.petshop.cart.dto;

import lombok.Data;

@Data
public class CartUpdateRequest {

    private Integer quantity;
    private Integer checked;
}
