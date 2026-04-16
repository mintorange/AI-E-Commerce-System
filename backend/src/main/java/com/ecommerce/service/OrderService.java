package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.mapper.OrderItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Transactional
    public Order createOrder(Long userId, Long addressId, List<Map<String, Object>> items) {
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(generateOrderNo());
        order.setAddressId(addressId);
        order.setStatus("pending_payment");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            Integer quantity = Integer.valueOf(item.get("quantity").toString());
            Product product = productService.getById(productId);

            if (product != null) {
                BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
                totalAmount = totalAmount.add(itemTotal);

                // Reduce stock and increase sales count
                product.setStock(product.getStock() - quantity);
                product.setSalesCount(product.getSalesCount() + quantity);
                productService.updateById(product);

                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(0L);
                orderItem.setProductId(productId);
                orderItem.setProductName(product.getName());
                orderItem.setProductImage(product.getImage());
                orderItem.setPrice(product.getPrice());
                orderItem.setQuantity(quantity);
                orderItem.setReviewed(0);
                orderItem.setCreatedAt(LocalDateTime.now());

                orderItemMapper.insert(orderItem);
            }
        }

        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);

        this.save(order);

        // Update orderId for order items
        QueryWrapper<OrderItem> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", 0L);
        List<OrderItem> orderItems = orderItemMapper.selectList(wrapper);
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.updateById(item);
        }

        return order;
    }

    public List<Order> findByUserId(Long userId, String status) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("created_at");
        return this.list(wrapper);
    }

    public Page<Order> findPage(int pageNum, int pageSize, String orderNo, String status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like("order_no", orderNo);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("created_at");
        return this.page(page, wrapper);
    }

    public Order findByOrderNo(String orderNo) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("order_no", orderNo);
        return this.getOne(wrapper);
    }

    public List<OrderItem> findItemsByOrderId(Long orderId) {
        QueryWrapper<OrderItem> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId);
        return orderItemMapper.selectList(wrapper);
    }

    public void updateStatus(Long orderId, String status) {
        Order order = this.getById(orderId);
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        
        if ("paid".equals(status)) {
            order.setPayTime(LocalDateTime.now());
        } else if ("shipped".equals(status)) {
            order.setShipTime(LocalDateTime.now());
        } else if ("completed".equals(status)) {
            order.setReceiveTime(LocalDateTime.now());
        }
        
        this.updateById(order);
    }

    public void updateReview(Long itemId, String review) {
        OrderItem item = orderItemMapper.selectById(itemId);
        item.setReviewed(1);
        item.setReview(review);
        item.setReviewTime(LocalDateTime.now());
        orderItemMapper.updateById(item);
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
}
