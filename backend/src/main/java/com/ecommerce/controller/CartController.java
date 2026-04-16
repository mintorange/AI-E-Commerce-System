package com.ecommerce.controller;

import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.service.CartService;
import com.ecommerce.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    // Get cart items for current user
    @GetMapping("/cart")
    public ResponseEntity<Map<String, Object>> getCartItems(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<CartItem> items = cartService.findByUserId(userId);
        List<Map<String, Object>> data = items.stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", item.getId());
            map.put("productId", item.getProductId());
            map.put("quantity", item.getQuantity());
            map.put("selected", item.getSelected());
            Product product = productService.getById(item.getProductId());
            if (product != null) {
                map.put("productName", product.getName());
                map.put("productImage", product.getImage());
                map.put("price", product.getPrice());
                map.put("stock", product.getStock());
                map.put("product", product);
            }
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", data);
        return ResponseEntity.ok(result);
    }

    // Add item to cart
    @PostMapping("/cart")
    public ResponseEntity<Map<String, Object>> addToCart(HttpServletRequest request, @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        Long productId = Long.valueOf(data.get("productId").toString());
        Integer quantity = Integer.valueOf(data.get("quantity").toString());
        cartService.addItem(userId, productId, quantity);
        result.put("success", true);
        result.put("message", "添加成功");
        return ResponseEntity.ok(result);
    }

    // Update cart item quantity
    @PutMapping("/cart/{id}")
    public ResponseEntity<Map<String, Object>> updateQuantity(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        Integer quantity = Integer.valueOf(data.get("quantity").toString());
        cartService.updateQuantityById(id, userId, quantity);
        result.put("success", true);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }

    // Toggle cart item selection
    @PutMapping("/cart/{id}/select")
    public ResponseEntity<Map<String, Object>> toggleSelect(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        Integer selected = Integer.valueOf(data.get("selected").toString());
        cartService.updateSelectedById(id, userId, selected);
        result.put("success", true);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }

    // Select all cart items
    @PutMapping("/cart/selectAll")
    public ResponseEntity<Map<String, Object>> selectAll(HttpServletRequest request, @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        Integer selected = Integer.valueOf(data.get("selected").toString());
        cartService.updateAllSelected(userId, selected);
        result.put("success", true);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }

    // Remove item from cart
    @DeleteMapping("/cart/{id}")
    public ResponseEntity<Map<String, Object>> removeFromCart(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        cartService.removeItemById(id, userId);
        result.put("success", true);
        result.put("message", "删除成功");
        return ResponseEntity.ok(result);
    }
}
