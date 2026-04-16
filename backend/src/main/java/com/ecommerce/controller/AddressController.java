package com.ecommerce.controller;

import com.ecommerce.entity.Address;
import com.ecommerce.service.AddressService;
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
public class AddressController {

    @Autowired
    private AddressService addressService;

    // Get current user's addresses
    @GetMapping("/user/addresses")
    public ResponseEntity<List<Address>> getMyAddresses(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Address> addresses = addressService.findByUserId(userId);
        return ResponseEntity.ok(addresses);
    }

    // Get default address
    @GetMapping("/user/addresses/default")
    public ResponseEntity<Address> getDefaultAddress(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Address address = addressService.findDefault(userId);
        return ResponseEntity.ok(address);
    }

    // Add address
    @PostMapping("/user/addresses")
    public ResponseEntity<Map<String, Object>> addAddress(HttpServletRequest request, @RequestBody Address address) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        address.setUserId(userId);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressService.setDefault(userId, null);
        }
        addressService.save(address);
        result.put("success", true);
        result.put("message", "添加成功");
        result.put("data", address);
        return ResponseEntity.ok(result);
    }

    // Update address
    @PutMapping("/user/addresses/{id}")
    public ResponseEntity<Map<String, Object>> updateAddress(HttpServletRequest request, @PathVariable Long id, @RequestBody Address address) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        address.setId(id);
        address.setUserId(userId);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressService.setDefault(userId, id);
        }
        addressService.updateById(address);
        result.put("success", true);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }

    // Delete address
    @DeleteMapping("/user/addresses/{id}")
    public ResponseEntity<Map<String, Object>> deleteAddress(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        addressService.removeById(id);
        result.put("success", true);
        result.put("message", "删除成功");
        return ResponseEntity.ok(result);
    }

    // Set default address
    @PutMapping("/user/addresses/{id}/default")
    public ResponseEntity<Map<String, Object>> setDefault(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        addressService.setDefault(userId, id);
        result.put("success", true);
        result.put("message", "设置成功");
        return ResponseEntity.ok(result);
    }
}
