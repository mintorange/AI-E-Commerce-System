package com.ecommerce.controller;

import com.ecommerce.entity.Category;
import com.ecommerce.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // Public API - no authentication required
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getAllCategories() {
        Map<String, Object> result = new HashMap<>();
        List<Category> categories = categoryService.findAll();
        result.put("success", true);
        result.put("data", categories);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/categories/level/{level}")
    public ResponseEntity<List<Category>> getCategoriesByLevel(@PathVariable Integer level) {
        List<Category> categories = categoryService.findByLevel(level);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/parent/{parentId}")
    public ResponseEntity<List<Category>> getCategoriesByParentId(@PathVariable Long parentId) {
        List<Category> categories = categoryService.findByParentId(parentId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        return ResponseEntity.ok(category);
    }

    // Admin API - authentication required
    @GetMapping("/admin/categories")
    public ResponseEntity<Map<String, Object>> getAdminCategories() {
        Map<String, Object> result = new HashMap<>();
        List<Category> categories = categoryService.findAll();
        result.put("success", true);
        result.put("list", categories);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/admin/categories")
    public ResponseEntity<Map<String, Object>> addCategory(@RequestBody Category category) {
        Map<String, Object> result = new HashMap<>();
        categoryService.save(category);
        result.put("success", true);
        result.put("message", "分类添加成功");
        result.put("data", category);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/categories/{id}")
    public ResponseEntity<Map<String, Object>> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        Map<String, Object> result = new HashMap<>();
        category.setId(id);
        categoryService.updateById(category);
        result.put("success", true);
        result.put("message", "分类更新成功");
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/admin/categories/{id}")
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        categoryService.removeById(id);
        result.put("success", true);
        result.put("message", "分类删除成功");
        return ResponseEntity.ok(result);
    }
}
