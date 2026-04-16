package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    @Autowired
    private CategoryService categoryService;

    // For user-facing pages - only active products
    public Page<Product> findPage(int pageNum, int pageSize, Long categoryId, String keyword) {
        return findPage(pageNum, pageSize, categoryId, keyword, 1);
    }

    // For admin - with isActive filter
    public Page<Product> findPage(int pageNum, int pageSize, Long categoryId, String keyword, Integer isActive) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        
        if (isActive != null) {
            wrapper.eq("is_active", isActive);
        }
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("name", keyword).or().like("description", keyword));
        }
        wrapper.orderByDesc("created_at");
        return this.page(page, wrapper);
    }

    public List<Product> findByCategoryId(Long categoryId) {
        // Get all category IDs including children
        List<Long> categoryIds = new ArrayList<>();
        categoryIds.add(categoryId);

        // Find all child categories
        List<Category> childCategories = categoryService.findByParentId(categoryId);
        for (Category child : childCategories) {
            categoryIds.add(child.getId());
            // Also get grandchildren
            List<Category> grandchildren = categoryService.findByParentId(child.getId());
            for (Category grandchild : grandchildren) {
                categoryIds.add(grandchild.getId());
            }
        }

        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.in("category_id", categoryIds);
        wrapper.eq("is_active", 1);
        return this.list(wrapper);
    }

    public List<Product> findFeatured() {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("is_featured", 1);
        wrapper.eq("is_active", 1);
        wrapper.orderByDesc("sales_count");
        return this.list(wrapper);
    }

    public List<Product> search(String keyword) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("is_active", 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("name", keyword).or().like("description", keyword));
        }
        return this.list(wrapper);
    }

    public List<Product> findHotProducts(int limit) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("is_active", 1);
        wrapper.orderByDesc("sales_count");
        wrapper.last("LIMIT " + limit);
        return this.list(wrapper);
    }
}
