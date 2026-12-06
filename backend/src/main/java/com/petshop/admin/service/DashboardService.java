package com.petshop.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.ai.entity.AiCostStat;
import com.petshop.ai.service.AiCostStatService;
import com.petshop.common.config.CacheConfig;
import com.petshop.order.entity.Order;
import com.petshop.order.entity.OrderItem;
import com.petshop.order.mapper.OrderItemMapper;
import com.petshop.order.mapper.OrderMapper;
import com.petshop.order.service.OrderService;
import com.petshop.product.entity.Category;
import com.petshop.product.entity.Product;
import com.petshop.product.mapper.CategoryMapper;
import com.petshop.product.mapper.ProductMapper;
import com.petshop.service.entity.Appointment;
import com.petshop.service.mapper.AppointmentMapper;
import com.petshop.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final AppointmentMapper appointmentMapper;
    private final AiCostStatService aiCostStatService;
    private final CategoryMapper categoryMapper;
    private final OrderService orderService;

    @Cacheable(cacheNames = CacheConfig.DASHBOARD, key = "'dashboard'", sync = true)
    public Map<String, Object> dashboard() {
        List<Order> paidOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .in(Order::getStatus, 2, 3, 4, 5));
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        BigDecimal totalSales = paidOrders.stream()
                .map(Order::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal todaySales = paidOrders.stream()
                .filter(o -> o.getPayTime() != null && o.getPayTime().isAfter(todayStart))
                .map(Order::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, todayStart));
        long totalOrders = orderMapper.selectCount(null);
        long totalUsers = userMapper.selectCount(null);
        long totalProducts = productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1));
        long pendingShipments = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 2));
        long todayAppointments = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .ge(Appointment::getCreateTime, todayStart));
        List<AiCostStat> aiCostStats = aiCostStatService.allStats();
        long aiCalls = aiCostStats.stream()
                .filter(s -> LocalDate.now().equals(s.getStatDate()))
                .mapToLong(s -> s.getCalls() == null ? 0 : s.getCalls())
                .sum();

        BigDecimal avgOrder = totalOrders == 0 ? BigDecimal.ZERO
                : totalSales.divide(BigDecimal.valueOf(Math.max(paidOrders.size(), 1)), 2, RoundingMode.HALF_UP);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSales", totalSales);
        result.put("todaySales", todaySales);
        result.put("todayOrders", todayOrders);
        result.put("totalOrders", totalOrders);
        result.put("totalUsers", totalUsers);
        result.put("totalProducts", totalProducts);
        result.put("pendingShipments", pendingShipments);
        result.put("todayAppointments", todayAppointments);
        result.put("aiCalls", aiCalls);
        result.put("avgOrderAmount", avgOrder);
        result.put("conversionRate", totalOrders == 0 ? 0
                : BigDecimal.valueOf(paidOrders.size() * 100.0 / totalOrders).setScale(1, RoundingMode.HALF_UP));

        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();
            BigDecimal sales = paidOrders.stream()
                    .filter(o -> o.getPayTime() != null && !o.getPayTime().isBefore(start) && o.getPayTime().isBefore(end))
                    .map(Order::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            List<Order> dayOrders = paidOrders.stream()
                    .filter(o -> o.getPayTime() != null && !o.getPayTime().isBefore(start) && o.getPayTime().isBefore(end))
                    .toList();
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", date.toString().substring(5));
            point.put("sales", sales);
            point.put("orders", dayOrders.size());
            trend.add(point);
        }
        result.put("trend", trend);

        List<OrderItem> paidItems = paidOrders.isEmpty() ? List.of()
                : orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .in(OrderItem::getOrderId, paidOrders.stream().map(Order::getId).toList()));
        Map<Long, List<OrderItem>> itemsByOrder = paidItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        Map<Long, Integer> quantityByProduct = new HashMap<>();
        itemsByOrder.values().forEach(items -> items.forEach(item ->
                quantityByProduct.merge(item.getProductId(), item.getQuantity(), Integer::sum)));

        List<Product> products = productMapper.selectList(null);
        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, Function.identity(), (a, b) -> a));
        List<Map<String, Object>> topProducts = quantityByProduct.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(6)
                .map(entry -> {
                    Product product = productMap.get(entry.getKey());
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", entry.getKey());
                    map.put("name", product == null ? "已删除商品" : product.getName());
                    map.put("image", product == null ? null : product.getMainImage());
                    map.put("quantity", entry.getValue());
                    map.put("amount", product == null ? BigDecimal.ZERO
                            : product.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
                    return map;
                }).toList();
        result.put("topProducts", topProducts);

        Map<Long, String> categoryNames = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<String, BigDecimal> categorySales = new LinkedHashMap<>();
        itemsByOrder.values().forEach(items -> items.forEach(item -> {
            Product product = productMap.get(item.getProductId());
            String name = product == null ? "其他" : categoryNames.getOrDefault(product.getCategoryId(), "其他");
            categorySales.merge(name, item.getTotalAmount() == null ? BigDecimal.ZERO : item.getTotalAmount(),
                    BigDecimal::add);
        }));
        result.put("categorySales", categorySales.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(e -> Map.of("name", e.getKey(), "value", e.getValue()))
                .toList());

        result.put("recentOrders", orderService.adminPage(null, null, 1, 6).getRecords());

        long totalAiCalls = aiCostStats.stream()
                .mapToLong(s -> s.getCalls() == null ? 0 : s.getCalls())
                .sum();
        long totalAiTokens = aiCostStats.stream()
                .mapToLong(s -> (s.getPromptTokens() == null ? 0 : s.getPromptTokens())
                        + (s.getCompletionTokens() == null ? 0 : s.getCompletionTokens()))
                .sum();
        BigDecimal totalAiCost = aiCostStats.stream()
                .map(s -> s.getCost() == null ? BigDecimal.ZERO : s.getCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("aiStats", Map.of("totalCalls", totalAiCalls, "tokens", totalAiTokens, "cost", totalAiCost));
        return result;
    }
}
