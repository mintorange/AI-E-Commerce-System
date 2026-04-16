package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.Category;
import com.ecommerce.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {

    public List<Category> findAll() {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("sort_order");
        return this.list(wrapper);
    }

    public List<Category> findByLevel(Integer level) {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("level", level);
        wrapper.orderByAsc("sort_order");
        return this.list(wrapper);
    }

    public List<Category> findByParentId(Long parentId) {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        if (parentId == null) {
            wrapper.isNull("parent_id");
        } else {
            wrapper.eq("parent_id", parentId);
        }
        wrapper.orderByAsc("sort_order");
        return this.list(wrapper);
    }
}
