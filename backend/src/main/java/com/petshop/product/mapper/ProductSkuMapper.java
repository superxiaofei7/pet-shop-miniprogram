package com.petshop.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petshop.product.entity.ProductSku;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ProductSkuMapper extends BaseMapper<ProductSku> {

    @Update("UPDATE pet_product_sku SET stock = stock - #{num} WHERE id = #{skuId} AND stock >= #{num}")
    int deductStock(@Param("skuId") Long skuId, @Param("num") int num);

    @Update("UPDATE pet_product_sku SET stock = stock + #{num} WHERE id = #{skuId}")
    int restoreStock(@Param("skuId") Long skuId, @Param("num") int num);
}
