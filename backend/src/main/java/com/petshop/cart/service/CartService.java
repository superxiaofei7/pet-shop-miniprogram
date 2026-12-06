package com.petshop.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.cart.dto.CartAddRequest;
import com.petshop.cart.dto.CartUpdateRequest;
import com.petshop.cart.entity.CartItem;
import com.petshop.cart.mapper.CartMapper;
import com.petshop.common.exception.BusinessException;
import com.petshop.product.entity.Product;
import com.petshop.product.entity.ProductSku;
import com.petshop.product.mapper.ProductMapper;
import com.petshop.product.mapper.ProductSkuMapper;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper skuMapper;
    private final StoreMapper storeMapper;

    public List<CartItem> list(Long userId) {
        List<CartItem> items = cartMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getCreateTime));
        items.forEach(this::fill);
        return items;
    }

    @Transactional
    public int add(Long userId, CartAddRequest request) {
        Product product = productMapper.selectById(request.getProductId());
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        if (product.getStoreId() != null) {
            Store store = storeMapper.selectById(product.getStoreId());
            if (store == null || store.getStatus() == null || store.getStatus() != 1) {
                throw new BusinessException("商品所属门店暂不可用");
            }
        }
        ProductSku sku = resolveSku(request.getSkuId(), product);
        int quantity = request.getQuantity() == null ? 1 : request.getQuantity();
        Integer stock = sku != null ? sku.getStock() : product.getStock();
        if (stock == null || stock < quantity) {
            throw new BusinessException("库存不足");
        }
        CartItem exists = cartMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, product.getId())
                .eq(request.getSkuId() != null, CartItem::getSkuId, request.getSkuId())
                .isNull(request.getSkuId() == null, CartItem::getSkuId)
                .last("LIMIT 1"));
        if (exists != null) {
            exists.setQuantity(exists.getQuantity() + quantity);
            if (exists.getQuantity() > stock) {
                throw new BusinessException("库存不足");
            }
            cartMapper.updateById(exists);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(product.getId());
            item.setSkuId(sku == null ? null : sku.getId());
            item.setQuantity(quantity);
            item.setChecked(1);
            cartMapper.insert(item);
        }
        return count(userId);
    }

    @Transactional
    public void update(Long userId, Long id, CartUpdateRequest request) {
        CartItem item = getOwned(userId, id);
        if (request.getQuantity() != null) {
            if (request.getQuantity() < 1) {
                throw new BusinessException("数量至少为 1");
            }
            item.setQuantity(request.getQuantity());
        }
        if (request.getChecked() != null) {
            item.setChecked(request.getChecked());
        }
        cartMapper.updateById(item);
    }

    public void delete(Long userId, Long id) {
        CartItem item = getOwned(userId, id);
        cartMapper.deleteById(item.getId());
    }

    @Transactional
    public void checkAll(Long userId, boolean checked) {
        List<CartItem> items = cartMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId));
        items.forEach(item -> {
            item.setChecked(checked ? 1 : 0);
            cartMapper.updateById(item);
        });
    }

    public int count(Long userId) {
        Long count = cartMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId));
        return count == null ? 0 : count.intValue();
    }

    private CartItem getOwned(Long userId, Long id) {
        CartItem item = cartMapper.selectById(id);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }
        return item;
    }

    private ProductSku resolveSku(Long skuId, Product product) {
        if (skuId == null) {
            Long activeSkuCount = skuMapper.selectCount(new LambdaQueryWrapper<ProductSku>()
                    .eq(ProductSku::getProductId, product.getId())
                    .eq(ProductSku::getStatus, 1));
            if (activeSkuCount != null && activeSkuCount > 0) {
                throw new BusinessException("请选择商品规格");
            }
            return null;
        }
        ProductSku sku = skuMapper.selectById(skuId);
        if (sku == null || !sku.getProductId().equals(product.getId()) || sku.getStatus() == null || sku.getStatus() != 1) {
            throw new BusinessException("商品规格不存在");
        }
        return sku;
    }

    private void fill(CartItem item) {
        Product product = productMapper.selectById(item.getProductId());
        if (product == null) {
            item.setProductStatus(0);
            item.setProductName("商品已失效");
            return;
        }
        item.setProductName(product.getName());
        item.setProductImage(product.getMainImage());
        item.setProductStatus(product.getStatus());
        item.setStoreId(product.getStoreId());
        if (product.getStoreId() != null) {
            Store store = storeMapper.selectById(product.getStoreId());
            item.setStoreName(store == null ? null : store.getName());
            if (store == null || store.getStatus() == null || store.getStatus() != 1) {
                item.setProductStatus(0);
                item.setProductName("所属门店已暂停营业");
                return;
            }
        }
        BigDecimal price = product.getPrice();
        if (item.getSkuId() != null) {
            ProductSku sku = skuMapper.selectById(item.getSkuId());
            if (sku != null) {
                item.setSkuName(sku.getSkuName());
                item.setStock(sku.getStock());
                price = sku.getPrice();
            }
        } else {
            item.setStock(product.getStock());
        }
        item.setPrice(price);
    }
}
