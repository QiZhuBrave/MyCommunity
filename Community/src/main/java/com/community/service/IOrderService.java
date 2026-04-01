package com.community.service;

import com.community.entity.Order;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单服务接口
 */
public interface IOrderService {

    /**
     * 创建订单
     */
    Order createOrder(Long userId, String title, String description,
                     String pickupAddress, String deliveryAddress,
                     String contactPhone, BigDecimal amount);

    /**
     * 接单
     */
    void acceptOrder(Long orderId, Long providerId);

    /**
     * 上传服务凭证
     */
    void uploadProof(Long orderId, Long providerId, String proofImages);

    /**
     * 确认完成订单
     */
    void confirmOrder(Long orderId, Long userId);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long userId);

    /**
     * 查询订单详情
     */
    Order getOrderById(Long orderId);

    /**
     * 查询我的订单
     */
    List<Order> getMyOrders(Long userId);

    /**
     * 查询我接的订单
     */
    List<Order> getMyAcceptedOrders(Long providerId);

    /**
     * 查询可接单列表
     */
    List<Order> getAvailableOrders();

    /**
     * 检查订单是否可以进行删除操作
     * @param orderId 订单 ID
     */
    void checkOrderDeletable(Long orderId);

    /**
     * 删除订单（物理删除）
     * @param orderId 订单 ID
     */
    void deleteOrder(Long orderId);

    /**
     * 统计用户未完成的订单数量
     * @param userId 用户 ID
     * @return 未完成订单数
     */
    int countOngoingOrders(Long userId);

}
