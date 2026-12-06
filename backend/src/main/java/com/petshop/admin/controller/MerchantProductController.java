package com.petshop.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petshop.admin.dto.ProductSaveRequest;
import com.petshop.common.api.PageResult;
import com.petshop.common.api.Result;
import com.petshop.common.config.CacheConfig;
import com.petshop.common.exception.BusinessException;
import com.petshop.product.dto.ProductVO;
import com.petshop.product.entity.Brand;
import com.petshop.product.entity.Category;
import com.petshop.product.entity.Product;
import com.petshop.product.mapper.BrandMapper;
import com.petshop.product.mapper.CategoryMapper;
import com.petshop.product.mapper.ProductMapper;
import com.petshop.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 门店范围内的商品接口。门店 ID 一律从已验证的商家身份取得，不接受客户端指定。
 */
@RestController
@RequestMapping("/api/merchant/v1/product")
@RequiredArgsConstructor
public class MerchantProductController {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;

    @GetMapping("/list")
    public Result<PageResult<ProductVO>> list(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        Long storeId = SecurityUtils.merchantStoreId();
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStoreId, storeId)
                .eq(status != null && status >= 0, Product::getStatus, status)
                .and(StringUtils.hasText(keyword), w -> w.like(Product::getName, keyword)
                        .or().like(Product::getTags, keyword))
                .orderByDesc(Product::getSortOrder)
                .orderByDesc(Product::getId);
        Page<Product> result = productMapper.selectPage(
                new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100)), wrapper);
        Map<Long, String> categories = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
        Map<Long, String> brands = brandMapper.selectList(null).stream()
                .collect(Collectors.toMap(Brand::getId, Brand::getName, (a, b) -> a));
        List<ProductVO> records = result.getRecords().stream().map(product -> {
            ProductVO view = ProductVO.from(product);
            view.setCategoryName(categories.get(product.getCategoryId()));
            view.setBrandName(brands.get(product.getBrandId()));
            return view;
        }).toList();
        return Result.ok(PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize()));
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.ok(ownedProduct(id, SecurityUtils.merchantStoreId()));
    }

    @PostMapping
    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD, CacheConfig.BRANDS}, allEntries = true)
    public Result<Product> create(@Valid @RequestBody ProductSaveRequest request) {
        Long storeId = SecurityUtils.merchantStoreId();
        Product product = new Product();
        apply(product, request);
        product.setStoreId(storeId);
        product.setSales(0);
        product.setDeleted(0);
        productMapper.insert(product);
        return Result.ok("商品创建成功", product);
    }

    @PutMapping("/{id}")
    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD, CacheConfig.BRANDS}, allEntries = true)
    public Result<Product> update(@PathVariable Long id, @Valid @RequestBody ProductSaveRequest request) {
        Long storeId = SecurityUtils.merchantStoreId();
        Product product = ownedProduct(id, storeId);
        apply(product, request);
        productMapper.updateById(product);
        return Result.ok("商品更新成功", product);
    }

    @PutMapping("/{id}/status")
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD}, allEntries = true)
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("商品状态无效");
        }
        Product product = ownedProduct(id, SecurityUtils.merchantStoreId());
        product.setStatus(status);
        productMapper.updateById(product);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD}, allEntries = true)
    public Result<Void> delete(@PathVariable Long id) {
        ownedProduct(id, SecurityUtils.merchantStoreId());
        productMapper.deleteById(id);
        return Result.ok();
    }

    private Product ownedProduct(Long id, Long storeId) {
        Product product = productMapper.selectOne(new LambdaQueryWrapper<Product>()
                .eq(Product::getId, id)
                .eq(Product::getStoreId, storeId));
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    private void apply(Product product, ProductSaveRequest request) {
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("销售价必须大于 0");
        }
        Category category = categoryMapper.selectById(request.getCategoryId());
        if (category == null || category.getStatus() == null || category.getStatus() != 1) {
            throw new BusinessException("商品分类不存在或已停用");
        }
        product.setCategoryId(category.getId());
        product.setBrandId(resolveBrandId(request));
        product.setName(request.getName());
        product.setSubtitle(request.getSubtitle());
        product.setMainImage(request.getMainImage());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setMemberPrice(request.getMemberPrice());
        product.setStock(request.getStock() == null ? 0 : request.getStock());
        product.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        product.setDetail(request.getDetail());
        product.setAiSummary(request.getAiSummary());
        product.setTags(request.getTags());
        product.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }

    private Long resolveBrandId(ProductSaveRequest request) {
        if (!StringUtils.hasText(request.getBrandName())) {
            if (request.getBrandId() != null) {
                Brand selected = brandMapper.selectById(request.getBrandId());
                if (selected == null || selected.getStatus() == null || selected.getStatus() != 1) {
                    throw new BusinessException("品牌不存在或已停用");
                }
            }
            return request.getBrandId();
        }
        String name = request.getBrandName().trim();
        Brand brand = brandMapper.selectList(null).stream()
                .filter(item -> item.getName() != null && item.getName().trim().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
        if (brand != null) {
            if (brand.getStatus() != null && brand.getStatus() == 0) {
                throw new BusinessException("该品牌已停用");
            }
            return brand.getId();
        }
        throw new BusinessException("该品牌尚未录入，请联系平台管理员添加品牌");
    }
}
