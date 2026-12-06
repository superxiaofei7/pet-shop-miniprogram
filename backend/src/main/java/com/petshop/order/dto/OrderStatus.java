package com.petshop.order.dto;

/**
 * 订单状态字典。
 */
public final class OrderStatus {

    public static final int UNPAID = 1;
    public static final int UNSHIPPED = 2;
    public static final int SHIPPED = 3;
    public static final int UNREVIEWED = 4;
    public static final int COMPLETED = 5;
    public static final int CANCELLED = 6;
    public static final int AFTERSALE = 7;

    private OrderStatus() {
    }

    public static String text(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case UNPAID -> "待支付";
            case UNSHIPPED -> "待发货";
            case SHIPPED -> "待收货";
            case UNREVIEWED -> "待评价";
            case COMPLETED -> "已完成";
            case CANCELLED -> "已取消";
            case AFTERSALE -> "售后中";
            default -> "未知";
        };
    }
}
