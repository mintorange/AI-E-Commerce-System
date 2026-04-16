package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.CartItem;
import com.ecommerce.mapper.CartItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CartService extends ServiceImpl<CartItemMapper, CartItem> {

    public List<CartItem> findByUserId(Long userId) {
        QueryWrapper<CartItem> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        return this.list(wrapper);
    }

    @Transactional
    public void addItem(Long userId, Long productId, Integer quantity) {
        QueryWrapper<CartItem> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("product_id", productId);
        CartItem existItem = this.getOne(wrapper);
        
        if (existItem != null) {
            existItem.setQuantity(existItem.getQuantity() + quantity);
            this.updateById(existItem);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(quantity);
            item.setSelected(1);
            this.save(item);
        }
    }

    public void updateQuantityById(Long id, Long userId, Integer quantity) {
        CartItem item = this.getById(id);
        if (item != null && item.getUserId().equals(userId)) {
            item.setQuantity(quantity);
            this.updateById(item);
        }
    }

    public void updateSelectedById(Long id, Long userId, Integer selected) {
        CartItem item = this.getById(id);
        if (item != null && item.getUserId().equals(userId)) {
            item.setSelected(selected);
            this.updateById(item);
        }
    }

    public void updateAllSelected(Long userId, Integer selected) {
        QueryWrapper<CartItem> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<CartItem> items = this.list(wrapper);
        for (CartItem item : items) {
            item.setSelected(selected);
            this.updateById(item);
        }
    }

    public void removeItemById(Long id, Long userId) {
        CartItem item = this.getById(id);
        if (item != null && item.getUserId().equals(userId)) {
            this.removeById(id);
        }
    }

    public void removeItem(Long userId, Long productId) {
        QueryWrapper<CartItem> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("product_id", productId);
        this.remove(wrapper);
    }

    public void clearByUserId(Long userId) {
        QueryWrapper<CartItem> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        this.remove(wrapper);
    }
}
