package com.community.service;

import com.community.entity.User;
import java.util.List;

/**
 * 用户服务接口
 */
public interface IUserService {

    /**
     * 根据 ID 查询用户
     */
    User getUserById(Long userId);

    /**
     * 查询所有用户
     */
    List<User> getAllUsers();

    /**
     * 更新用户信息
     */
    void updateUser(Long userId, String nickname, Integer userType);

    /**
     * 更新用户状态
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 查询服务者列表
     */
    List<User> getProviders();

    /**
     * 检查用户是否可以删除
     * @param userId 用户 ID
     */
    void checkUserDeletable(Long userId);

    /**
     * 删除用户
     * @param userId 用户 ID
     */
    void deleteUser(Long userId);

    /**
     * 统计用户未完成的订单数量（作为发单方）
     * @param userId 用户 ID
     * @return 未完成订单数
     */
    int countUserOngoingOrders(Long userId);

    /**
     * 统计用户未完成的订单数量（作为服务方）
     * @param providerId 服务者 ID
     * @return 未完成订单数
     */
    int countProviderOngoingOrders(Long providerId);

}
