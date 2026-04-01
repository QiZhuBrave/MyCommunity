package com.community.controller;

import com.community.common.Result;
import com.community.dto.AdminLoginRequest;
import com.community.dto.UserStatusRequest;
import com.community.entity.Order;
import com.community.entity.ProviderCertification;
import com.community.entity.User;
import com.community.service.IAdminService;
import com.community.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器 - RESTful风格
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private IAdminService adminService;

    @Autowired
    private IUserService userService;

    /**
     * 管理员登录
     * POST /api/admin/sessions
     */
    @PostMapping("/sessions")
    public Result<Map<String, String>> login(@RequestBody AdminLoginRequest loginRequest) {
        String token = adminService.login(loginRequest.getUsername(), loginRequest.getPassword());
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.success(data);
    }

    /**
     * 查询所有用户
     * GET /api/admin/users
     */
    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        return Result.success(users);
    }

    /**
     * 更新用户状态
     * PUT /api/admin/users/{id}/status
     */
    @PutMapping("/users/{id}/status")
    public Result<?> updateUserStatus(@PathVariable Long id,
                                     @RequestBody UserStatusRequest statusRequest) {
        adminService.updateUserStatus(id, statusRequest.getStatus());
        return Result.success("操作成功");
    }

    /**
     * 查询所有订单
     * GET /api/admin/orders
     */
    @GetMapping("/orders")
    public Result<List<Order>> getAllOrders() {
        List<Order> orders = adminService.getAllOrders();
        return Result.success(orders);
    }

    /**
     * 查询所有认证记录
     * GET /api/admin/certifications
     */
    @GetMapping("/certifications")
    public Result<List<ProviderCertification>> getAllCertifications() {
        List<ProviderCertification> certifications = adminService.getAllCertifications();
        return Result.success(certifications);
    }

    /**
     * 删除订单
     * DELETE /api/admin/orders/{id}
     */
    @DeleteMapping("/orders/{id}")
    public Result<?> deleteOrder(@PathVariable Long id) {
        adminService.deleteOrder(id);
        return Result.success("操作成功");
    }

    /**
     * 删除用户
     * DELETE /api/admin/users/{id}
     */
    @DeleteMapping("/users/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return Result.success("操作成功");
    }

    /**
     * 查询用户未完成订单数
     * GET /api/admin/users/{id}/ongoing-orders
     */
    @GetMapping("/users/{id}/ongoing-orders")
    public Result<Integer> getUserOngoingOrders(@PathVariable Long id) {
        int count = userService.countUserOngoingOrders(id);
        return Result.success(count);
    }

}
