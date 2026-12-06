package com.petshop.product.controller;

import com.petshop.common.api.PageResult;
import com.petshop.common.api.Result;
import com.petshop.order.entity.Review;
import com.petshop.product.dto.HomeVO;
import com.petshop.product.dto.ProductQuery;
import com.petshop.product.dto.ProductVO;
import com.petshop.product.entity.Brand;
import com.petshop.product.entity.Category;
import com.petshop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/home")
    public Result<HomeVO> home() {
        return Result.ok(productService.home());
    }

    @GetMapping("/product/list")
    public Result<PageResult<ProductVO>> list(ProductQuery query) {
        return Result.ok(productService.page(query));
    }

    @GetMapping("/product/search")
    public Result<PageResult<ProductVO>> search(ProductQuery query) {
        return Result.ok(productService.page(query));
    }

    @GetMapping("/product/recommend")
    public Result<List<ProductVO>> recommend(@RequestParam(defaultValue = "8") int limit) {
        return Result.ok(productService.recommend(limit));
    }

    @GetMapping("/product/{id}")
    public Result<ProductVO> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id));
    }

    @GetMapping("/product/{id}/reviews")
    public Result<List<Review>> reviews(@PathVariable Long id) {
        return Result.ok(productService.reviews(id));
    }

    @GetMapping("/category/tree")
    public Result<List<Category>> categories() {
        return Result.ok(productService.categoryTree());
    }

    @GetMapping("/brand/list")
    public Result<List<Brand>> brands() {
        return Result.ok(productService.brands());
    }
}
