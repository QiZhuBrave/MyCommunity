package com.community.service;

import com.community.entity.Admin;
import com.community.entity.Order;
import com.community.entity.ProviderCertification;
import com.community.entity.User;
import java.util.List;

/**
 * 管理员服务接口
 */
public interface IAdminService {

    /**
     * 管理员登录
     */
    String login(String username, String password);

    /**
     * 查询所有用户
     */
    List<User> getAllUsers();

    /**
     * 查询所有订单
     */
    List<Order> getAllOrders();

    /**
     * 查询所有认证记录
     */
    List<ProviderCertification> getAllCertifications();

    /**
     * 更新用户状态
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 删除订单
     */
    void deleteOrder(Long orderId);

    /**
     * 删除用户
     */
    void deleteUser(Long userId);

}
