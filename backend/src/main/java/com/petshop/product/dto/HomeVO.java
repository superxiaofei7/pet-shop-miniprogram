package com.petshop.product.dto;

import com.petshop.product.entity.Brand;
import com.petshop.product.entity.Category;
import com.petshop.service.entity.ServiceItem;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class HomeVO {

    private List<Map<String, String>> banners;
    private List<Category> categories;
    private List<ProductVO> hotProducts;
    private List<ProductVO> newProducts;
    private List<ServiceItem> services;
    private List<Brand> brands;
    private List<String> announcements;
}
