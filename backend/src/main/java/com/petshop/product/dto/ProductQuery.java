package com.petshop.product.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductQuery {

    private long page = 1;
    private long size = 12;
    private Long categoryId;
    private Long brandId;
    private Long storeId;
    private String keyword;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    /** default / sales / priceAsc / priceDesc / newest */
    private String sort = "default";
}
