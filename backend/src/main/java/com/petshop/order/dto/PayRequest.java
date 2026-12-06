package com.petshop.order.dto;

import lombok.Data;

@Data
public class PayRequest {

    /** 1 微信支付，2 支付宝 */
    private Integer payType = 1;
}
