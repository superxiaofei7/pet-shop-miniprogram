package com.petshop.common.api;

import lombok.Getter;

/**
 * 统一错误码，与《项目全流程建设方案》4.4.2 保持一致。
 */
@Getter
public enum ResultCode {

    SUCCESS(0, "成功"),
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    SERVER_ERROR(500, "服务器内部错误"),

    PRODUCT_OFF_SHELF(1001, "商品已下架"),
    STOCK_NOT_ENOUGH(1002, "库存不足"),

    ORDER_NOT_FOUND(2001, "订单不存在"),
    ORDER_STATUS_ERROR(2002, "订单状态异常"),
    PAY_FAILED(2003, "支付失败"),

    COUPON_UNAVAILABLE(3001, "优惠券不可用"),

    AI_UNAVAILABLE(4001, "AI 服务暂不可用"),
    AI_LIMIT(4002, "AI 调用次数已达上限");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
