package com.petshop.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petshop.product.entity.Product;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 乐观锁扣减库存：影响行数为 0 表示库存不足。
     */
    @Update("UPDATE pet_product SET stock = stock - #{num}, sales = sales + #{num} " +
            "WHERE id = #{productId} AND stock >= #{num} AND deleted = 0")
    int deductStock(@Param("productId") Long productId, @Param("num") int num);

    @Update("UPDATE pet_product SET stock = stock + #{num}, sales = GREATEST(sales - #{num}, 0) WHERE id = #{productId}")
    int restoreStock(@Param("productId") Long productId, @Param("num") int num);
}
