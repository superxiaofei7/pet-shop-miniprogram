package com.petshop.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.order.dto.OrderStatus;
import com.petshop.order.entity.Order;
import com.petshop.order.mapper.OrderMapper;
import com.petshop.product.entity.Product;
import com.petshop.product.mapper.ProductMapper;
import com.petshop.service.entity.Appointment;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.AppointmentMapper;
import com.petshop.service.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MerchantDashboardService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final AppointmentMapper appointmentMapper;
    private final StoreMapper storeMapper;

    public Map<String, Object> dashboard(Long storeId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        List<Order> paidOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStoreId, storeId)
                .in(Order::getStatus, OrderStatus.UNSHIPPED, OrderStatus.SHIPPED,
                        OrderStatus.UNREVIEWED, OrderStatus.COMPLETED));

        BigDecimal todaySales = paidOrders.stream()
                .filter(order -> order.getPayTime() != null && !order.getPayTime().isBefore(todayStart))
                .map(Order::getPayAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        Store store = storeMapper.selectById(storeId);
        result.put("storeName", store == null ? "" : store.getName());
        result.put("todaySales", todaySales);
        result.put("todayOrders", orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStoreId, storeId)
                .ge(Order::getCreateTime, todayStart)));
        result.put("totalOrders", orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStoreId, storeId)));
        result.put("pendingShipments", orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStoreId, storeId)
                .eq(Order::getStatus, OrderStatus.UNSHIPPED)));
        result.put("totalProducts", productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getStoreId, storeId)));
        result.put("todayAppointments", appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getStoreId, storeId)
                .ge(Appointment::getCreateTime, todayStart)));
        return result;
    }
}
