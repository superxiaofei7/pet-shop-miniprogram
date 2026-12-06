package com.petshop.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petshop.common.api.PageResult;
import com.petshop.common.config.CacheConfig;
import com.petshop.common.exception.BusinessException;
import com.petshop.order.entity.Review;
import com.petshop.order.mapper.ReviewMapper;
import com.petshop.product.dto.HomeVO;
import com.petshop.product.dto.ProductQuery;
import com.petshop.product.dto.ProductVO;
import com.petshop.product.entity.Brand;
import com.petshop.product.entity.Category;
import com.petshop.product.entity.Product;
import com.petshop.product.entity.ProductImage;
import com.petshop.product.entity.ProductSku;
import com.petshop.product.mapper.BrandMapper;
import com.petshop.product.mapper.CategoryMapper;
import com.petshop.product.mapper.ProductImageMapper;
import com.petshop.product.mapper.ProductMapper;
import com.petshop.product.mapper.ProductSkuMapper;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.StoreMapper;
import com.petshop.service.entity.ServiceItem;
import com.petshop.service.mapper.ServiceItemMapper;
import com.petshop.user.entity.User;
import com.petshop.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final StoreMapper storeMapper;
    private final ProductSkuMapper skuMapper;
    private final ProductImageMapper imageMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final ReviewMapper reviewMapper;
    private final UserMapper userMapper;

    public PageResult<ProductVO> page(ProductQuery query) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1);
        if (query.getStoreId() != null) {
            requireActiveStore(query.getStoreId());
            wrapper.eq(Product::getStoreId, query.getStoreId());
        } else {
            applyActiveStoreFilter(wrapper);
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, query.getCategoryId());
        }
        if (query.getBrandId() != null) {
            wrapper.eq(Product::getBrandId, query.getBrandId());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            wrapper.and(w -> w.like(Product::getName, kw)
                    .or().like(Product::getSubtitle, kw)
                    .or().like(Product::getTags, kw));
        }
        if (query.getMinPrice() != null) {
            wrapper.ge(Product::getPrice, query.getMinPrice());
        }
        if (query.getMaxPrice() != null) {
            wrapper.le(Product::getPrice, query.getMaxPrice());
        }
        switch (query.getSort() == null ? "default" : query.getSort()) {
            case "sales" -> wrapper.orderByDesc(Product::getSales);
            case "priceAsc" -> wrapper.orderByAsc(Product::getPrice);
            case "priceDesc" -> wrapper.orderByDesc(Product::getPrice);
            case "newest" -> wrapper.orderByDesc(Product::getCreateTime);
            default -> wrapper.orderByDesc(Product::getSortOrder).orderByDesc(Product::getSales);
        }
        long size = Math.min(Math.max(query.getSize(), 1), 50);
        Page<Product> page = productMapper.selectPage(new Page<>(Math.max(query.getPage(), 1), size), wrapper);
        Map<Long, String> categoryNames = categoryMap();
        Map<Long, String> brandNames = brandMap();
        Map<Long, String> storeNames = storeMap();
        List<ProductVO> records = page.getRecords().stream().map(p -> {
            ProductVO vo = ProductVO.from(p);
            vo.setCategoryName(categoryNames.get(p.getCategoryId()));
            vo.setBrandName(brandNames.get(p.getBrandId()));
            vo.setStoreName(p.getStoreId() == null ? null : storeNames.get(p.getStoreId()));
            return vo;
        }).toList();
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Cacheable(cacheNames = CacheConfig.PRODUCT_DETAIL, key = "#id", sync = true)
    public ProductVO detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        if (product.getStoreId() != null) {
            requireActiveStore(product.getStoreId());
        }
        ProductVO vo = ProductVO.from(product);
        vo.setSkus(skuMapper.selectList(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, id).eq(ProductSku::getStatus, 1)
                .orderByAsc(ProductSku::getPrice)));
        vo.setImages(imageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, id).orderByAsc(ProductImage::getSortOrder)));
        vo.setCategoryName(categoryMap().get(product.getCategoryId()));
        vo.setBrandName(brandMap().get(product.getBrandId()));
        Store store = product.getStoreId() == null ? null : storeMapper.selectById(product.getStoreId());
        vo.setStoreName(store == null ? null : store.getName());
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, id).eq(Review::getStatus, 1));
        vo.setReviewCount((long) reviews.size());
        vo.setRating(reviews.isEmpty() ? 5.0 : reviews.stream().mapToInt(Review::getRating).average().orElse(5.0));
        return vo;
    }

    @Cacheable(cacheNames = CacheConfig.RECOMMEND, key = "#limit", sync = true)
    public List<ProductVO> recommend(int limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1);
        applyActiveStoreFilter(wrapper);
        List<Product> products = productMapper.selectList(wrapper
                .orderByDesc(Product::getSales)
                .last("LIMIT " + Math.min(Math.max(limit, 1), 20)));
        Map<Long, String> storeNames = storeMap();
        return products.stream().map(product -> {
            ProductVO view = ProductVO.from(product);
            view.setStoreName(product.getStoreId() == null ? null : storeNames.get(product.getStoreId()));
            return view;
        }).toList();
    }

    public List<Review> reviews(Long productId) {
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .eq(Review::getStatus, 1)
                .orderByDesc(Review::getCreateTime)
                .last("LIMIT 50"));
        reviews.forEach(r -> {
            if (r.getAnonymous() != null && r.getAnonymous() == 1) {
                r.setNickname("匿名用户");
            } else {
                User user = userMapper.selectById(r.getUserId());
                r.setNickname(user == null ? "宠物家长" : user.getNickname());
                r.setAvatar(user == null ? null : user.getAvatar());
            }
        });
        return reviews;
    }

    @Cacheable(cacheNames = CacheConfig.CATEGORIES, key = "'tree'", sync = true)
    public List<Category> categoryTree() {
        List<Category> all = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSortOrder));
        Map<Long, Category> roots = new HashMap<>();
        for (Category category : all) {
            if (category.getParentId() == null || category.getParentId() == 0) {
                roots.put(category.getId(), category);
            }
        }
        for (Category category : all) {
            if (category.getParentId() != null && category.getParentId() != 0) {
                Category parent = roots.get(category.getParentId());
                if (parent != null) {
                    parent.getChildren().add(category);
                }
            }
        }
        return new ArrayList<>(roots.values());
    }

    @Cacheable(cacheNames = CacheConfig.BRANDS, key = "'all'", sync = true)
    public List<Brand> brands() {
        return brandMapper.selectList(new LambdaQueryWrapper<Brand>()
                .eq(Brand::getStatus, 1).orderByAsc(Brand::getSortOrder));
    }

    @Cacheable(cacheNames = CacheConfig.HOME, key = "'home'", sync = true)
    public HomeVO home() {
        HomeVO home = new HomeVO();
        home.setBanners(List.of(
                Map.of("image", "/images/banners/banner1.svg", "title", "毛孩子的冬日补给站", "subtitle", "主粮满 199 减 30", "link", "/products?categoryId=1"),
                Map.of("image", "/images/banners/banner2.svg", "title", "洗护美容 新客立减", "subtitle", "到店服务 专业呵护", "link", "/services"),
                Map.of("image", "/images/banners/banner3.svg", "title", "智能用品焕新季", "subtitle", "让养宠更简单", "link", "/products?categoryId=8")
        ));
        home.setCategories(categoryTree());
        home.setHotProducts(recommend(8));
        Map<Long, String> storeNames = storeMap();
        LambdaQueryWrapper<Product> newest = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1);
        applyActiveStoreFilter(newest);
        home.setNewProducts(productMapper.selectList(newest
                        .orderByDesc(Product::getCreateTime).last("LIMIT 4"))
                .stream().map(product -> {
                    ProductVO view = ProductVO.from(product);
                    view.setStoreName(product.getStoreId() == null ? null : storeNames.get(product.getStoreId()));
                    return view;
                }).toList());
        home.setServices(serviceItemMapper.selectList(new LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getStatus, 1).orderByDesc(ServiceItem::getSales).last("LIMIT 4")));
        home.setBrands(brands());
        home.setAnnouncements(List.of(
                "双十二预热开启：全场满 199 减 30，会员再享 95 折",
                "冬季寄养预约紧张，建议提前 3 天预订",
                "新用户注册即送 100 积分与 10 元无门槛券"
        ));
        return home;
    }

    public Product getAvailable(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        return product;
    }

    public static BigDecimal scale(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.setScale(2, RoundingMode.HALF_UP);
    }

    private Map<Long, String> categoryMap() {
        return categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
    }

    private Map<Long, String> brandMap() {
        return brandMapper.selectList(null).stream()
                .collect(Collectors.toMap(Brand::getId, Brand::getName, (a, b) -> a));
    }

    private Map<Long, String> storeMap() {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>().eq(Store::getStatus, 1)).stream()
                .collect(Collectors.toMap(Store::getId, Store::getName, (a, b) -> a));
    }

    private List<Long> activeStoreIds() {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>().eq(Store::getStatus, 1))
                .stream().map(Store::getId).toList();
    }

    private void applyActiveStoreFilter(LambdaQueryWrapper<Product> wrapper) {
        List<Long> activeIds = activeStoreIds();
        wrapper.and(w -> {
            w.isNull(Product::getStoreId);
            if (!activeIds.isEmpty()) {
                w.or().in(Product::getStoreId, activeIds);
            }
        });
    }

    private void requireActiveStore(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("商品所属门店暂不可用");
        }
    }
}
