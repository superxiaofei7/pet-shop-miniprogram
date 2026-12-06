package com.petshop.job;

import com.petshop.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单定时任务：超时取消、自动确认收货。
 *
 * <p>生产环境可迁移到 XXL-Job 分布式调度，见《建设方案》4.8。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderJob {

    private final OrderService orderService;

    @Value("${petshop.order.auto-confirm-days:7}")
    private int autoConfirmDays;

    @Scheduled(fixedDelay = 60_000, initialDelay = 20_000)
    public void cancelTimeoutOrders() {
        int count = orderService.cancelTimeoutOrders();
        if (count > 0) {
            log.info("自动取消超时订单 {} 笔", count);
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void autoConfirmOrders() {
        int count = orderService.autoConfirmOrders(autoConfirmDays);
        if (count > 0) {
            log.info("自动确认收货 {} 笔", count);
        }
    }
}
