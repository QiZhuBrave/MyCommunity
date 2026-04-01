package com.community.service.impl;

import com.community.common.BusinessException;
import com.community.common.ResultCode;
import com.community.entity.Order;
import com.community.entity.User;
import com.community.mapper.OrderMapper;
import com.community.mapper.UserMapper;
import com.community.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 根据 ID 获取用户信息
     */
    @Override
    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    /**
     * 更新用户信息
     */
    @Override
    public void updateUser(Long userId, String nickname, Integer userType) {
        User user = getUserById(userId);
        user.setNickname(nickname);
        user.setUserType(userType);
        userMapper.update(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userMapper.selectAll();
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        userMapper.updateStatus(userId, status);
    }

    @Override
    public List<User> getProviders() {
        return userMapper.selectByUserType(1);
    }

    /**
     * 检查用户是否可以删除
     */
    @Override
    public void checkUserDeletable(Long userId) {
        User user = getUserById(userId);
        
        // 检查用户是否有进行中的订单
        List<Order> ongoingOrders = orderMapper.selectByUserId(userId);
        for (Order order : ongoingOrders) {
            // 进行中的订单：已接单 (1)、服务中 (2)、待确认 (3)、已完成 (4)
            if (order.getStatus() == 1 || order.getStatus() == 2 || 
                order.getStatus() == 3 || order.getStatus() == 4) {
                throw new BusinessException("用户有进行中的订单，无法删除");
            }
        }
        
        // 检查用户作为服务者是否有进行中的订单
        List<Order> acceptedOrders = orderMapper.selectByProviderId(userId);
        for (Order order : acceptedOrders) {
            if (order.getStatus() == 1 || order.getStatus() == 2 || 
                order.getStatus() == 3 || order.getStatus() == 4) {
                throw new BusinessException("用户有进行中的服务订单，无法删除");
            }
        }
    }

    /**
     * 删除用户
     */
    @Override
    @Transactional
    public void deleteUser(Long userId) {
        // 检查用户是否可删除
        checkUserDeletable(userId);
        
        userMapper.deleteById(userId);
    }

    /**
     * 统计用户未完成的订单数量（作为发单方）
     */
    @Override
    public int countUserOngoingOrders(Long userId) {
        List<Order> orders = orderMapper.selectByUserId(userId);
        int count = 0;
        for (Order order : orders) {
            if (order.getStatus() == 1 || order.getStatus() == 2 || 
                order.getStatus() == 3 || order.getStatus() == 4) {
                count++;
            }
        }
        return count;
    }

    /**
     * 统计用户未完成的订单数量（作为服务方）
     */
    @Override
    public int countProviderOngoingOrders(Long providerId) {
        List<Order> orders = orderMapper.selectByProviderId(providerId);
        int count = 0;
        for (Order order : orders) {
            if (order.getStatus() == 1 || order.getStatus() == 2 || 
                order.getStatus() == 3 || order.getStatus() == 4) {
                count++;
            }
        }
        return count;
    }

}