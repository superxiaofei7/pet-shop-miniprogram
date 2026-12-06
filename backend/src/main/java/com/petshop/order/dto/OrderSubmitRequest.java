package com.petshop.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderSubmitRequest {

    @NotNull(message = "请选择收货地址")
    private Long addressId;

    /** 购物车结算时传入 */
    private List<Long> cartItemIds;

    /** 立即购买时传入 */
    private Long productId;
    private Long skuId;
    private Integer quantity;

    /** 用户优惠券 ID（pet_user_coupon.id） */
    private Long couponId;

    /** 使用积分数量 */
    private Integer pointsUsed = 0;

    private String remark;
}
