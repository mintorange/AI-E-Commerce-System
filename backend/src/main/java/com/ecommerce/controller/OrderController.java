package com.ecommerce.controller;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Address;
import com.ecommerce.entity.Product;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.AddressService;
import com.ecommerce.service.CartService;
import com.ecommerce.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    // Preview order before creating
    @PostMapping("/orders/preview")
    public ResponseEntity<Map<String, Object>> previewOrder(HttpServletRequest request, @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        
        Long addressId = Long.valueOf(data.get("addressId").toString());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");
        
        Address address = addressService.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "地址不存在");
            return ResponseEntity.ok(result);
        }
        
        List<Map<String, Object>> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            Integer quantity = Integer.valueOf(item.get("quantity").toString());
            Product product = productService.getById(productId);
            if (product != null) {
                Map<String, Object> orderItem = new HashMap<>();
                orderItem.put("productId", productId);
                orderItem.put("productName", product.getName());
                orderItem.put("productImage", product.getImage());
                orderItem.put("price", product.getPrice());
                orderItem.put("quantity", quantity);
                orderItems.add(orderItem);
                totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            }
        }
        
        result.put("success", true);
        result.put("address", address);
        result.put("items", orderItems);
        result.put("totalAmount", totalAmount);
        return ResponseEntity.ok(result);
    }

    // Create order
    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> createOrder(HttpServletRequest request, @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        
        Long addressId = Long.valueOf(data.get("addressId").toString());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");
        
        Address address = addressService.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "地址不存在");
            return ResponseEntity.ok(result);
        }
        
        Order order = orderService.createOrder(userId, addressId, items);
        if (address != null) {
            order.setReceiver(address.getReceiver());
            order.setPhone(address.getPhone());
            order.setShippingAddress(address.getProvince() + " " + address.getCity() + " " + address.getDistrict() + " " + address.getDetailAddress());
            orderService.updateById(order);
        }
        
        // Clear cart after order created
        cartService.clearByUserId(userId);
        
        result.put("success", true);
        result.put("message", "订单创建成功");
        result.put("data", order);
        return ResponseEntity.ok(result);
    }

    // Get user's orders
    @GetMapping("/orders")
    public ResponseEntity<Map<String, Object>> getMyOrders(HttpServletRequest request, @RequestParam(required = false) String status) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        List<Order> orders = orderService.findByUserId(userId, status);
        
        List<Map<String, Object>> orderList = new ArrayList<>();
        for (Order order : orders) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getId());
            orderMap.put("orderNo", order.getOrderNo());
            orderMap.put("totalAmount", order.getTotalAmount());
            orderMap.put("payAmount", order.getPayAmount());
            orderMap.put("status", order.getStatus());
            orderMap.put("receiver", order.getReceiver());
            orderMap.put("phone", order.getPhone());
            orderMap.put("shippingAddress", order.getShippingAddress());
            orderMap.put("logisticsNo", order.getLogisticsNo());
            orderMap.put("payTime", order.getPayTime());
            orderMap.put("shipTime", order.getShipTime());
            orderMap.put("receiveTime", order.getReceiveTime());
            orderMap.put("createdAt", order.getCreatedAt());
            
            List<OrderItem> items = orderService.findItemsByOrderId(order.getId());
            orderMap.put("items", items);
            orderList.add(orderMap);
        }
        
        result.put("success", true);
        result.put("data", orderList);
        return ResponseEntity.ok(result);
    }

    // Get order detail
    @GetMapping("/orders/{id}")
    public ResponseEntity<Map<String, Object>> getOrderDetail(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return ResponseEntity.ok(result);
        }
        
        List<OrderItem> items = orderService.findItemsByOrderId(id);
        
        result.put("success", true);
        result.put("order", order);
        result.put("items", items);
        return ResponseEntity.ok(result);
    }

    // Cancel order
    @PutMapping("/orders/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return ResponseEntity.ok(result);
        }
        
        if (!"pending_payment".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "订单无法取消");
            return ResponseEntity.ok(result);
        }
        
        orderService.updateStatus(id, "cancelled");
        result.put("success", true);
        result.put("message", "订单已取消");
        return ResponseEntity.ok(result);
    }

    // Confirm receipt
    @PutMapping("/orders/{id}/receive")
    public ResponseEntity<Map<String, Object>> confirmReceive(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return ResponseEntity.ok(result);
        }
        
        if (!"shipped".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "订单无法确认收货");
            return ResponseEntity.ok(result);
        }
        
        orderService.updateStatus(id, "completed");
        result.put("success", true);
        result.put("message", "确认收货成功");
        return ResponseEntity.ok(result);
    }

    // Mock payment - simulate payment success
    @PostMapping("/orders/{id}/pay")
    public ResponseEntity<Map<String, Object>> payOrder(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();

        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return ResponseEntity.ok(result);
        }

        if (!"pending_payment".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "订单状态不正确");
            return ResponseEntity.ok(result);
        }

        // Simulate payment - update status to pending_ship
        order.setPayTime(java.time.LocalDateTime.now());
        order.setStatus("pending_ship");
        orderService.updateById(order);

        result.put("success", true);
        result.put("message", "支付成功");
        return ResponseEntity.ok(result);
    }

    // Submit review
    @PostMapping("/orders/{id}/review")
    public ResponseEntity<Map<String, Object>> submitReview(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        
        Long itemId = Long.valueOf(data.get("itemId").toString());
        String review = (String) data.get("review");
        
        orderService.updateReview(itemId, review);
        
        result.put("success", true);
        result.put("message", "评价成功");
        return ResponseEntity.ok(result);
    }

    // ============ Admin APIs ============
    
    @GetMapping("/admin/orders")
    public ResponseEntity<Map<String, Object>> getAdminOrders(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String status) {
        
        Map<String, Object> result = new HashMap<>();
        var page = orderService.findPage(pageNum, pageSize, orderNo, status);
        
        List<Map<String, Object>> orderList = new ArrayList<>();
        for (Order order : page.getRecords()) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getId());
            orderMap.put("orderNo", order.getOrderNo());
            orderMap.put("userId", order.getUserId());
            orderMap.put("totalAmount", order.getTotalAmount());
            orderMap.put("payAmount", order.getPayAmount());
            orderMap.put("status", order.getStatus());
            orderMap.put("receiver", order.getReceiver());
            orderMap.put("phone", order.getPhone());
            orderMap.put("shippingAddress", order.getShippingAddress());
            orderMap.put("logisticsNo", order.getLogisticsNo());
            orderMap.put("createdAt", order.getCreatedAt());
            
            List<OrderItem> items = orderService.findItemsByOrderId(order.getId());
            orderMap.put("items", items);
            orderList.add(orderMap);
        }
        
        result.put("success", true);
        result.put("list", orderList);
        result.put("total", page.getTotal());
        result.put("pages", page.getPages());
        result.put("current", page.getCurrent());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/orders/{id}")
    public ResponseEntity<Map<String, Object>> getAdminOrderDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Order order = orderService.getById(id);
        List<OrderItem> items = orderService.findItemsByOrderId(id);
        result.put("success", true);
        result.put("order", order);
        result.put("items", items);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/orders/{id}/ship")
    public ResponseEntity<Map<String, Object>> shipOrder(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        String logisticsNo = (String) data.get("logisticsNo");
        
        Order order = orderService.getById(id);
        if (order == null) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return ResponseEntity.ok(result);
        }
        
        if (!"pending_ship".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "订单状态不正确");
            return ResponseEntity.ok(result);
        }
        
        order.setLogisticsNo(logisticsNo);
        orderService.updateStatus(id, "shipped");
        result.put("success", true);
        result.put("message", "发货成功");
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/orders/{id}/close")
    public ResponseEntity<Map<String, Object>> closeOrder(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Order order = orderService.getById(id);
        
        if (order == null) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return ResponseEntity.ok(result);
        }
        
        if (!"pending_payment".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "订单状态不正确");
            return ResponseEntity.ok(result);
        }
        
        orderService.updateStatus(id, "cancelled");
        result.put("success", true);
        result.put("message", "关闭成功");
        return ResponseEntity.ok(result);
    }
}
