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
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.StoreMapper;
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

@RestController
@RequestMapping("/api/admin/v1/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final StoreMapper storeMapper;

    @GetMapping("/list")
    public Result<PageResult<ProductVO>> list(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Long categoryId,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(categoryId != null, Product::getCategoryId, categoryId)
                .eq(status != null && status >= 0, Product::getStatus, status)
                .and(StringUtils.hasText(keyword), w -> w.like(Product::getName, keyword)
                        .or().like(Product::getTags, keyword))
                .orderByDesc(Product::getSortOrder)
                .orderByDesc(Product::getId);
        Page<Product> result = productMapper.selectPage(new Page<>(Math.max(page, 1), Math.min(size, 100)), wrapper);
        Map<Long, String> categories = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
        Map<Long, String> brands = brandMapper.selectList(null).stream()
                .collect(Collectors.toMap(Brand::getId, Brand::getName, (a, b) -> a));
        List<ProductVO> records = result.getRecords().stream().map(p -> {
            ProductVO vo = ProductVO.from(p);
            vo.setCategoryName(categories.get(p.getCategoryId()));
            vo.setBrandName(brands.get(p.getBrandId()));
            return vo;
        }).toList();
        return Result.ok(PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize()));
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return Result.ok(product);
    }

    @PostMapping
    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD, CacheConfig.BRANDS}, allEntries = true)
    public Result<Product> create(@Valid @RequestBody ProductSaveRequest request) {
        Product product = new Product();
        apply(product, request);
        product.setStoreId(resolveStoreId(request.getStoreId()));
        product.setSales(0);
        product.setDeleted(0);
        productMapper.insert(product);
        return Result.ok("创建成功", product);
    }

    @PutMapping("/{id}")
    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD, CacheConfig.BRANDS}, allEntries = true)
    public Result<Product> update(@PathVariable Long id, @Valid @RequestBody ProductSaveRequest request) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        apply(product, request);
        if (request.getStoreId() != null) {
            product.setStoreId(resolveStoreId(request.getStoreId()));
        }
        productMapper.updateById(product);
        return Result.ok("保存成功", product);
    }

    @PutMapping("/{id}/status")
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD}, allEntries = true)
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus(status);
        productMapper.updateById(product);
        return Result.ok();
    }

    @PutMapping("/{id}/store")
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD}, allEntries = true)
    public Result<Void> assignStore(@PathVariable Long id,
                                    @RequestParam(required = false) Long storeId) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (storeId != null) {
            Store store = storeMapper.selectById(storeId);
            if (store == null || store.getStatus() == null || store.getStatus() != 1) {
                throw new BusinessException("门店不存在或已停用");
            }
        }
        product.setStoreId(storeId);
        productMapper.updateById(product);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD}, allEntries = true)
    public Result<Void> delete(@PathVariable Long id) {
        productMapper.deleteById(id);
        return Result.ok();
    }

    private void apply(Product product, ProductSaveRequest request) {
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("销售价必须大于 0");
        }
        product.setCategoryId(request.getCategoryId());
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
            return request.getBrandId();
        }
        String brandName = request.getBrandName().trim();
        Brand brand = brandMapper.selectList(null).stream()
                .filter(item -> item.getName() != null && item.getName().trim().equalsIgnoreCase(brandName))
                .findFirst()
                .orElse(null);
        if (brand != null) {
            if (brand.getStatus() != null && brand.getStatus() == 0) {
                throw new BusinessException("该品牌已停用，请填写其他品牌名称");
            }
            return brand.getId();
        }
        brand = new Brand();
        brand.setName(brandName);
        brand.setStatus(1);
        brand.setSortOrder(0);
        brandMapper.insert(brand);
        return brand.getId();
    }

    private Long resolveStoreId(Long requestedStoreId) {
        if (requestedStoreId == null || requestedStoreId == -1L) {
            return null;
        }
        if (requestedStoreId <= 0) {
            throw new BusinessException("门店无效");
        }
        Store store = storeMapper.selectById(requestedStoreId);
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("门店不存在或已停用");
        }
        return store.getId();
    }
}
