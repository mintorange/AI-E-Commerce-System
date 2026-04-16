package com.ecommerce.controller;

import com.ecommerce.config.JwtUtil;
import com.ecommerce.entity.User;
import com.ecommerce.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/admin/login")
    public ResponseEntity<Map<String, Object>> adminLogin(@RequestBody Map<String, String> loginData) {
        Map<String, Object> result = new HashMap<>();
        String username = loginData.get("username");
        String password = loginData.get("password");

        User user = userService.findByUsername(username);
        
        if (user != null && "admin".equals(user.getRole()) && passwordEncoder.matches(password, user.getPassword())) {
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("token", token);
            result.put("username", user.getUsername());
            result.put("role", user.getRole());
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/admin/logout")
    public ResponseEntity<Map<String, Object>> adminLogout() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/password")
    public ResponseEntity<Map<String, Object>> changeAdminPassword(HttpServletRequest request, @RequestBody Map<String, String> passwordData) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> result = new HashMap<>();
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");

        User user = userService.getById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            result.put("success", false);
            result.put("message", "原密码错误");
            return ResponseEntity.ok(result);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userService.updateById(user);
        result.put("success", true);
        result.put("message", "密码修改成功");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/users")
    public ResponseEntity<Map<String, Object>> getAdminUsers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        
        Map<String, Object> result = new HashMap<>();
        var users = userService.findPage(pageNum, pageSize, keyword);
        
        result.put("success", true);
        result.put("list", users.getRecords());
        result.put("total", users.getTotal());
        result.put("pages", users.getPages());
        result.put("current", users.getCurrent());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/users/{id}")
    public ResponseEntity<Map<String, Object>> getAdminUserDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        result.put("success", true);
        result.put("data", user);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/admin/users/{id}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> data) {
        Map<String, Object> result = new HashMap<>();
        User user = userService.getById(id);
        user.setStatus(data.get("status"));
        userService.updateById(user);
        result.put("success", true);
        result.put("message", "状态更新成功");
        return ResponseEntity.ok(result);
    }
}
