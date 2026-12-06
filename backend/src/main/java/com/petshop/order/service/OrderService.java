package com.petshop.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petshop.cart.entity.CartItem;
import com.petshop.cart.mapper.CartMapper;
import com.petshop.common.api.PageResult;
import com.petshop.common.api.ResultCode;
import com.petshop.common.config.CacheConfig;
import com.petshop.common.exception.BusinessException;
import com.petshop.marketing.entity.CouponTemplate;
import com.petshop.marketing.entity.UserCoupon;
import com.petshop.marketing.mapper.CouponTemplateMapper;
import com.petshop.marketing.mapper.UserCouponMapper;
import com.petshop.order.dto.OrderStatus;
import com.petshop.order.dto.OrderSubmitRequest;
import com.petshop.order.dto.PayRequest;
import com.petshop.order.dto.ReviewRequest;
import com.petshop.order.entity.Order;
import com.petshop.order.entity.OrderItem;
import com.petshop.order.entity.OrderLog;
import com.petshop.order.entity.Payment;
import com.petshop.order.entity.Review;
import com.petshop.order.entity.Shipment;
import com.petshop.order.mapper.OrderItemMapper;
import com.petshop.order.mapper.OrderLogMapper;
import com.petshop.order.mapper.OrderMapper;
import com.petshop.order.mapper.PaymentMapper;
import com.petshop.order.mapper.ReviewMapper;
import com.petshop.order.mapper.ShipmentMapper;
import com.petshop.product.entity.Product;
import com.petshop.product.entity.ProductSku;
import com.petshop.product.mapper.ProductMapper;
import com.petshop.product.mapper.ProductSkuMapper;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.StoreMapper;
import com.petshop.user.entity.Address;
import com.petshop.user.entity.User;
import com.petshop.user.mapper.AddressMapper;
import com.petshop.user.mapper.UserMapper;
import com.petshop.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 订单核心服务：下单、支付（演示 Mock）、取消、确认收货、评价、物流。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderLogMapper orderLogMapper;
    private final PaymentMapper paymentMapper;
    private final ShipmentMapper shipmentMapper;
    private final ReviewMapper reviewMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper skuMapper;
    private final StoreMapper storeMapper;
    private final AddressMapper addressMapper;
    private final UserMapper userMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final UserService userService;

    @Value("${petshop.order.unpaid-timeout-minutes:30}")
    private int unpaidTimeoutMinutes;

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD}, allEntries = true)
    public Order submit(Long userId, OrderSubmitRequest request) {
        Address address = addressMapper.selectById(request.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        List<OrderItem> items = buildItems(userId, request);
        if (items.isEmpty()) {
            throw new BusinessException("请选择要购买的商品");
        }
        Long storeId = resolveSingleStoreId(items);
        if (storeId != null) {
            Store store = storeMapper.selectById(storeId);
            if (store == null || store.getStatus() == null || store.getStatus() != 1) {
                throw new BusinessException("商品所属门店暂不可用，请返回购物车调整商品");
            }
        }
        BigDecimal total = items.stream()
                .map(OrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal freight = total.compareTo(new BigDecimal("99")) >= 0 ? BigDecimal.ZERO : new BigDecimal("10.00");

        BigDecimal discount = BigDecimal.ZERO;
        UserCoupon userCoupon = null;
        if (request.getCouponId() != null) {
            userCoupon = userCouponMapper.selectById(request.getCouponId());
            if (userCoupon == null || !userCoupon.getUserId().equals(userId) || userCoupon.getStatus() != 0) {
                throw new BusinessException(ResultCode.COUPON_UNAVAILABLE);
            }
            if (userCoupon.getExpireTime() != null && userCoupon.getExpireTime().isBefore(LocalDateTime.now())) {
                throw new BusinessException(ResultCode.COUPON_UNAVAILABLE, "优惠券已过期");
            }
            CouponTemplate template = couponTemplateMapper.selectById(userCoupon.getTemplateId());
            if (template == null || template.getStatus() != 1) {
                throw new BusinessException(ResultCode.COUPON_UNAVAILABLE);
            }
            if (total.compareTo(template.getThreshold() == null ? BigDecimal.ZERO : template.getThreshold()) < 0) {
                throw new BusinessException(ResultCode.COUPON_UNAVAILABLE, "未达到优惠券使用门槛");
            }
            discount = template.getType() != null && template.getType() == 2
                    ? total.multiply(BigDecimal.ONE.subtract(template.getDiscount()))
                    : template.getDiscount();
            discount = discount.min(total).setScale(2, RoundingMode.HALF_UP);
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        int pointsUsed = request.getPointsUsed() == null ? 0 : Math.max(request.getPointsUsed(), 0);
        if (pointsUsed > 0) {
            if (user.getPoints() == null || user.getPoints() < pointsUsed) {
                throw new BusinessException("积分不足");
            }
            int maxPoints = total.multiply(new BigDecimal("0.3")).multiply(new BigDecimal("100")).intValue();
            if (pointsUsed > maxPoints) {
                throw new BusinessException("积分最多抵扣订单金额的 30%");
            }
        }
        BigDecimal pointsAmount = new BigDecimal(pointsUsed)
                .divide(new BigDecimal("100"), 2, RoundingMode.DOWN);

        BigDecimal payAmount = total.subtract(discount).subtract(pointsAmount).add(freight)
                .max(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);

        // 数据库乐观锁扣减库存，防止超卖
        for (OrderItem item : items) {
            int affected = productMapper.deductStock(item.getProductId(), item.getQuantity());
            if (affected == 0) {
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH, item.getProductName() + " 库存不足");
            }
            if (item.getSkuId() != null) {
                int skuAffected = skuMapper.deductStock(item.getSkuId(), item.getQuantity());
                if (skuAffected == 0) {
                    throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH, item.getProductName() + " 规格库存不足");
                }
            }
        }

        if (pointsUsed > 0) {
            userService.deductPoints(userId, pointsUsed);
        }
        if (userCoupon != null) {
            userCoupon.setStatus(1);
            userCoupon.setUseTime(LocalDateTime.now());
            userCouponMapper.updateById(userCoupon);
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setStoreId(storeId);
        order.setTotalAmount(total);
        order.setPayAmount(payAmount);
        order.setFreight(freight);
        order.setDiscountAmount(discount);
        order.setCouponId(request.getCouponId());
        order.setPointsUsed(pointsUsed);
        order.setPointsAmount(pointsAmount);
        order.setStatus(OrderStatus.UNPAID);
        order.setReceiverName(address.getReceiver());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(fullAddress(address));
        order.setRemark(request.getRemark());
        orderMapper.insert(order);

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        if (request.getCartItemIds() != null && !request.getCartItemIds().isEmpty()) {
            // 仅删除当前用户自己的购物车条目，避免越权删除
            cartMapper.delete(new LambdaQueryWrapper<CartItem>()
                    .eq(CartItem::getUserId, userId)
                    .in(CartItem::getId, request.getCartItemIds()));
        }

        writeLog(order.getId(), "CREATE", "用户", "提交订单，待支付");
        return detail(userId, order.getId());
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD}, allEntries = true)
    public Map<String, Object> pay(Long userId, Long orderId, PayRequest request) {
        Order order = getOwned(userId, orderId);
        if (order.getStatus() != OrderStatus.UNPAID) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "当前订单不可支付");
        }
        int payType = request.getPayType() == null ? 1 : request.getPayType();
        String transactionId = "MOCK" + System.currentTimeMillis();
        LocalDateTime now = LocalDateTime.now();

        order.setStatus(OrderStatus.UNSHIPPED);
        order.setPayType(payType);
        order.setPayTime(now);
        order.setTransactionId(transactionId);
        orderMapper.updateById(order);

        Payment payment = new Payment();
        payment.setPaymentNo("PAY" + order.getOrderNo().substring(2));
        payment.setOrderId(order.getId());
        payment.setOrderNo(order.getOrderNo());
        payment.setUserId(userId);
        payment.setAmount(order.getPayAmount());
        payment.setPayType(payType);
        payment.setStatus(1);
        payment.setTransactionId(transactionId);
        payment.setPayTime(now);
        paymentMapper.insert(payment);

        int awardPoints = order.getPayAmount().intValue() * 10;
        userService.addPoints(userId, awardPoints, "ORDER", "订单 " + order.getOrderNo() + " 消费奖励");
        writeLog(order.getId(), "PAY", "用户", "支付成功（演示环境模拟支付）");

        return Map.of(
                "orderId", order.getId(),
                "orderNo", order.getOrderNo(),
                "payAmount", order.getPayAmount(),
                "payType", payType,
                "status", OrderStatus.UNSHIPPED,
                "transactionId", transactionId,
                "mock", true,
                "message", "演示环境已模拟支付成功"
        );
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.HOME, CacheConfig.PRODUCT_DETAIL, CacheConfig.RECOMMEND,
            CacheConfig.DASHBOARD}, allEntries = true)
    public void cancel(Long userId, Long orderId) {
        Order order = getOwned(userId, orderId);
        cancelInternal(order, "用户");
    }

    @Transactional
    public void cancelInternal(Order order, String operator) {
        if (order.getStatus() != OrderStatus.UNPAID) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "仅待支付订单可以取消");
        }
        List<OrderItem> items = items(order.getId());
        for (OrderItem item : items) {
            productMapper.restoreStock(item.getProductId(), item.getQuantity());
            if (item.getSkuId() != null) {
                skuMapper.restoreStock(item.getSkuId(), item.getQuantity());
            }
        }
        if (order.getPointsUsed() != null && order.getPointsUsed() > 0) {
            userService.refundPoints(order.getUserId(), order.getPointsUsed());
        }
        if (order.getCouponId() != null) {
            UserCoupon coupon = userCouponMapper.selectById(order.getCouponId());
            if (coupon != null && coupon.getStatus() == 1) {
                coupon.setStatus(0);
                coupon.setUseTime(null);
                userCouponMapper.updateById(coupon);
            }
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);
        writeLog(order.getId(), "CANCEL", operator, "订单已取消，库存与优惠已释放");
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD}, allEntries = true)
    public void confirm(Long userId, Long orderId) {
        Order order = getOwned(userId, orderId);
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "当前订单不可确认收货");
        }
        order.setStatus(OrderStatus.UNREVIEWED);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
        writeLog(order.getId(), "CONFIRM", "用户", "确认收货");
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD}, allEntries = true)
    public void ship(Long orderId, String company, String trackingNo) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        shipOrder(order, company, trackingNo, "管理员");
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD}, allEntries = true)
    public void merchantShip(Long storeId, Long orderId, String company, String trackingNo) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStoreId, storeId));
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        shipOrder(order, company, trackingNo, "商家");
    }

    private void shipOrder(Order order, String company, String trackingNo, String operator) {
        Long orderId = order.getId();
        if (order.getStatus() != OrderStatus.UNSHIPPED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "当前订单不可发货");
        }
        order.setStatus(OrderStatus.SHIPPED);
        order.setShipTime(LocalDateTime.now());
        orderMapper.updateById(order);

        Shipment shipment = new Shipment();
        shipment.setOrderId(orderId);
        shipment.setCompany(company);
        shipment.setTrackingNo(trackingNo);
        shipment.setStatus(1);
        shipment.setShippedTime(LocalDateTime.now());
        shipment.setTraces("[{\"time\":\"" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                + "\",\"desc\":\"商家已发货，等待揽收\"}]");
        shipmentMapper.insert(shipment);
        writeLog(orderId, "SHIP", operator, company + " " + trackingNo);
    }

    public PageResult<Order> page(Long userId, Integer status, long page, long size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null && status > 0, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 50)), wrapper);
        fillBatch(result.getRecords());
        return PageResult.of(result);
    }

    public Order detail(Long userId, Long orderId) {
        Order order = getOwned(userId, orderId);
        fill(order);
        return order;
    }

    public Order adminDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        fill(order);
        return order;
    }

    public PageResult<Order> adminPage(Integer status, String keyword, long page, long size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(status != null && status > 0, Order::getStatus, status)
                .and(keyword != null && !keyword.isBlank(),
                        w -> w.like(Order::getOrderNo, keyword).or().like(Order::getReceiverName, keyword))
                .orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100)), wrapper);
        fillBatch(result.getRecords());
        return PageResult.of(result);
    }

    public PageResult<Order> merchantPage(Long storeId, Integer status, String keyword, long page, long size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getStoreId, storeId)
                .eq(status != null && status > 0, Order::getStatus, status)
                .and(keyword != null && !keyword.isBlank(),
                        w -> w.like(Order::getOrderNo, keyword).or().like(Order::getReceiverName, keyword))
                .orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(
                new Page<>(Math.max(page, 1), Math.min(Math.max(size, 1), 100)), wrapper);
        fillBatch(result.getRecords());
        return PageResult.of(result);
    }

    public Order merchantDetail(Long storeId, Long orderId) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStoreId, storeId));
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        fill(order);
        return order;
    }

    public Shipment logistics(Long userId, Long orderId) {
        Order order = getOwned(userId, orderId);
        return shipmentMapper.selectOne(new LambdaQueryWrapper<Shipment>()
                .eq(Shipment::getOrderId, order.getId())
                .orderByDesc(Shipment::getId)
                .last("LIMIT 1"));
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.PRODUCT_DETAIL, CacheConfig.DASHBOARD}, allEntries = true)
    public void review(Long userId, Long orderId, ReviewRequest request) {
        Order order = getOwned(userId, orderId);
        if (order.getStatus() != OrderStatus.UNREVIEWED && order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "当前订单不可评价");
        }
        List<OrderItem> orderItems = items(orderId);
        Long productId = request.getProductId();
        if (productId == null) {
            productId = orderItems.isEmpty() ? null : orderItems.get(0).getProductId();
        }
        Long reviewedProductId = productId;
        if (reviewedProductId == null || orderItems.stream()
                .noneMatch(item -> Objects.equals(item.getProductId(), reviewedProductId))) {
            throw new BusinessException("只能评价本订单购买的商品");
        }
        Long exists = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .eq(Review::getUserId, userId)
                .eq(Review::getProductId, reviewedProductId));
        if (exists != null && exists > 0) {
            throw new BusinessException("该商品已评价");
        }
        Review review = new Review();
        review.setUserId(userId);
        review.setOrderId(orderId);
        review.setProductId(reviewedProductId);
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setImages(request.getImages());
        review.setAnonymous(request.getAnonymous() == null ? 0 : request.getAnonymous());
        review.setStatus(1);
        reviewMapper.insert(review);

        if (order.getStatus() == OrderStatus.UNREVIEWED) {
            order.setStatus(OrderStatus.COMPLETED);
            orderMapper.updateById(order);
        }
        userService.addPoints(userId, 20, "REVIEW", "发表商品评价");
        writeLog(orderId, "REVIEW", "用户", "发表商品评价");
    }

    public List<OrderLog> logs(Long orderId) {
        return orderLogMapper.selectList(new LambdaQueryWrapper<OrderLog>()
                .eq(OrderLog::getOrderId, orderId).orderByAsc(OrderLog::getCreateTime));
    }

    @Transactional
    public int cancelTimeoutOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(unpaidTimeoutMinutes);
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.UNPAID)
                .lt(Order::getCreateTime, deadline)
                .last("LIMIT 100"));
        int count = 0;
        for (Order order : orders) {
            try {
                cancelInternal(order, "系统");
                count++;
            } catch (Exception e) {
                log.warn("自动取消订单失败: {}", order.getOrderNo(), e);
            }
        }
        return count;
    }

    @Transactional
    public int autoConfirmOrders(int days) {
        LocalDateTime deadline = LocalDateTime.now().minusDays(days);
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.SHIPPED)
                .lt(Order::getShipTime, deadline)
                .last("LIMIT 100"));
        for (Order order : orders) {
            order.setStatus(OrderStatus.UNREVIEWED);
            order.setReceiveTime(LocalDateTime.now());
            orderMapper.updateById(order);
            writeLog(order.getId(), "AUTO_CONFIRM", "系统", "发货超过 " + days + " 天，自动确认收货");
        }
        return orders.size();
    }

    public Order getOwned(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    public List<OrderItem> items(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
    }

    /**
     * 批量填充明细与物流，避免订单列表的 N+1 查询。
     */
    private void fillBatch(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        List<Long> orderIds = orders.stream().map(Order::getId).toList();
        List<Long> storeIds = orders.stream().map(Order::getStoreId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, Store> storeMap = storeIds.isEmpty() ? Map.of()
                : storeMapper.selectList(new LambdaQueryWrapper<Store>().in(Store::getId, storeIds))
                .stream().collect(Collectors.toMap(Store::getId, store -> store, (first, second) -> first));
        Map<Long, List<OrderItem>> itemsByOrder = orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds))
                .stream().collect(Collectors.groupingBy(OrderItem::getOrderId));
        Map<Long, Shipment> shipmentByOrder = shipmentMapper.selectList(
                        new LambdaQueryWrapper<Shipment>()
                                .in(Shipment::getOrderId, orderIds)
                                .orderByDesc(Shipment::getId))
                .stream().collect(Collectors.toMap(Shipment::getOrderId, s -> s, (first, second) -> first));

        for (Order order : orders) {
            order.setItems(itemsByOrder.getOrDefault(order.getId(), List.of()));
            order.setStatusText(OrderStatus.text(order.getStatus()));
            if (order.getStoreId() != null) {
                Store store = storeMap.get(order.getStoreId());
                order.setStoreName(store == null ? null : store.getName());
            }
            Shipment shipment = shipmentByOrder.get(order.getId());
            if (shipment != null) {
                order.setShipmentCompany(shipment.getCompany());
                order.setTrackingNo(shipment.getTrackingNo());
            }
        }
    }

    private void fill(Order order) {
        order.setItems(items(order.getId()));
        order.setStatusText(OrderStatus.text(order.getStatus()));
        if (order.getStoreId() != null) {
            Store store = storeMapper.selectById(order.getStoreId());
            order.setStoreName(store == null ? null : store.getName());
        }
        Shipment shipment = shipmentMapper.selectOne(new LambdaQueryWrapper<Shipment>()
                .eq(Shipment::getOrderId, order.getId())
                .orderByDesc(Shipment::getId).last("LIMIT 1"));
        if (shipment != null) {
            order.setShipmentCompany(shipment.getCompany());
            order.setTrackingNo(shipment.getTrackingNo());
        }
    }

    private List<OrderItem> buildItems(Long userId, OrderSubmitRequest request) {
        List<OrderItem> items = new ArrayList<>();
        if (request.getCartItemIds() != null && !request.getCartItemIds().isEmpty()) {
            List<CartItem> cartItems = cartMapper.selectBatchIds(request.getCartItemIds());
            for (CartItem cart : cartItems) {
                if (!cart.getUserId().equals(userId)) {
                    continue;
                }
                Product product = productMapper.selectById(cart.getProductId());
                if (product == null || product.getStatus() != 1) {
                    throw new BusinessException("购物车中存在已下架商品");
                }
                ProductSku sku = resolveOrderSku(cart.getSkuId(), product);
                BigDecimal price = sku == null ? product.getPrice() : sku.getPrice();
                OrderItem item = new OrderItem();
                item.setProductId(product.getId());
                item.setStoreId(product.getStoreId());
                item.setSkuId(sku == null ? null : sku.getId());
                item.setProductName(product.getName());
                item.setProductImage(product.getMainImage());
                item.setSkuName(sku == null ? "默认规格" : sku.getSkuName());
                item.setPrice(price);
                item.setQuantity(cart.getQuantity());
                item.setTotalAmount(price.multiply(BigDecimal.valueOf(cart.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP));
                items.add(item);
            }
        } else if (request.getProductId() != null) {
            Product product = productMapper.selectById(request.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException("商品不存在或已下架");
            }
            ProductSku sku = resolveOrderSku(request.getSkuId(), product);
            int quantity = request.getQuantity() == null ? 1 : Math.max(request.getQuantity(), 1);
            BigDecimal price = sku == null ? product.getPrice() : sku.getPrice();
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setStoreId(product.getStoreId());
            item.setSkuId(sku == null ? null : sku.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setSkuName(sku == null ? "默认规格" : sku.getSkuName());
            item.setPrice(price);
            item.setQuantity(quantity);
            item.setTotalAmount(price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP));
            items.add(item);
        }
        return items;
    }

    private Long resolveSingleStoreId(List<OrderItem> items) {
        Set<Long> storeIds = new HashSet<>();
        items.forEach(item -> storeIds.add(item.getStoreId()));
        if (storeIds.size() > 1) {
            throw new BusinessException("一个订单只能购买同一门店的商品，请分开下单");
        }
        return storeIds.iterator().next();
    }

    private ProductSku resolveOrderSku(Long skuId, Product product) {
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
        if (sku == null || !Objects.equals(sku.getProductId(), product.getId())
                || sku.getStatus() == null || sku.getStatus() != 1) {
            throw new BusinessException("商品规格不存在或已下架");
        }
        return sku;
    }

    private void writeLog(Long orderId, String action, String operator, String remark) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setAction(action);
        log.setOperator(operator);
        log.setRemark(remark);
        orderLogMapper.insert(log);
    }

    private String fullAddress(Address address) {
        return String.join("",
                nullToEmpty(address.getProvince()),
                nullToEmpty(address.getCity()),
                nullToEmpty(address.getDistrict()),
                nullToEmpty(address.getDetail()));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String generateOrderNo() {
        return "PS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
