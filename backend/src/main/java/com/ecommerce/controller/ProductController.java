package com.ecommerce.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.entity.Product;
import com.ecommerce.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductService productService;

    // Public APIs - no authentication required
    @GetMapping("/products/featured")
    public ResponseEntity<List<Product>> getFeaturedProducts() {
        List<Product> products = productService.findFeatured();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam(required = false) String keyword) {
        List<Product> products = productService.search(keyword);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/products/category/{id}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable Long id) {
        List<Product> products = productService.findByCategoryId(id);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getById(id);
        return ResponseEntity.ok(product);
    }

    // Admin APIs - authentication required
    @GetMapping("/admin/products")
    public ResponseEntity<Map<String, Object>> getAdminProducts(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer isActive) {

        Map<String, Object> result = new HashMap<>();
        Page<Product> page = productService.findPage(pageNum, pageSize, categoryId, keyword, isActive);

        result.put("success", true);
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        result.put("pages", page.getPages());
        result.put("current", page.getCurrent());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/admin/products")
    public ResponseEntity<Map<String, Object>> addProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        product.setSalesCount(0);
        productService.save(product);
        result.put("success", true);
        result.put("message", "商品添加成功");
        result.put("data", product);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/products/{id}")
    public ResponseEntity<Map<String, Object>> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        product.setId(id);
        productService.updateById(product);
        result.put("success", true);
        result.put("message", "商品更新成功");
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/admin/products/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        productService.removeById(id);
        result.put("success", true);
        result.put("message", "商品删除成功");
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/products/{id}/status")
    public ResponseEntity<Map<String, Object>> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, Integer> data) {
        Map<String, Object> result = new HashMap<>();
        Product product = productService.getById(id);
        product.setIsActive(data.get("isActive"));
        productService.updateById(product);
        result.put("success", true);
        result.put("message", "商品状态更新成功");
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/products/{id}/featured")
    public ResponseEntity<Map<String, Object>> updateProductFeatured(@PathVariable Long id, @RequestBody Map<String, Integer> data) {
        Map<String, Object> result = new HashMap<>();
        Product product = productService.getById(id);
        product.setIsFeatured(data.get("isFeatured"));
        productService.updateById(product);
        result.put("success", true);
        result.put("message", "推荐状态更新成功");
        return ResponseEntity.ok(result);
    }
}
