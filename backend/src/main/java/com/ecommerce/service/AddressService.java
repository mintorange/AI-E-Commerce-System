package com.ecommerce.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.Address;
import com.ecommerce.mapper.AddressMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AddressService extends ServiceImpl<AddressMapper, Address> {

    public List<Address> findByUserId(Long userId) {
        QueryWrapper<Address> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("is_default");
        return this.list(wrapper);
    }

    public Address findDefault(Long userId) {
        QueryWrapper<Address> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("is_default", 1);
        return this.getOne(wrapper);
    }

    public void setDefault(Long userId, Long addressId) {
        this.lambdaUpdate().eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 0).update();
        this.lambdaUpdate().eq(Address::getId, addressId)
                .set(Address::getIsDefault, 1).update();
    }
}
