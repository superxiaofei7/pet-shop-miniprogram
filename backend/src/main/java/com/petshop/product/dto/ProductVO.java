package com.petshop.product.dto;

import com.petshop.product.entity.Product;
import com.petshop.product.entity.ProductImage;
import com.petshop.product.entity.ProductSku;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductVO {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;
    private Long storeId;
    private String storeName;
    private String name;
    private String subtitle;
    private String mainImage;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private BigDecimal memberPrice;
    private Integer sales;
    private Integer stock;
    private Integer status;
    private String detail;
    private String aiSummary;
    private String tags;
    private LocalDateTime createTime;

    private List<ProductSku> skus;
    private List<ProductImage> images;
    private Double rating;
    private Long reviewCount;

    public static ProductVO from(Product product) {
        ProductVO vo = new ProductVO();
        vo.setId(product.getId());
        vo.setCategoryId(product.getCategoryId());
        vo.setBrandId(product.getBrandId());
        vo.setStoreId(product.getStoreId());
        vo.setName(product.getName());
        vo.setSubtitle(product.getSubtitle());
        vo.setMainImage(product.getMainImage());
        vo.setPrice(product.getPrice());
        vo.setOriginalPrice(product.getOriginalPrice());
        vo.setMemberPrice(product.getMemberPrice());
        vo.setSales(product.getSales());
        vo.setStock(product.getStock());
        vo.setStatus(product.getStatus());
        vo.setDetail(product.getDetail());
        vo.setAiSummary(product.getAiSummary());
        vo.setTags(product.getTags());
        vo.setCreateTime(product.getCreateTime());
        return vo;
    }
}
