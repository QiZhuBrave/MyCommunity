 package com.community.service.impl;

import com.community.common.BusinessException;
import com.community.common.ResultCode;
import com.community.entity.Order;
import com.community.entity.ProviderCertification;
import com.community.entity.User;
import com.community.mapper.OrderMapper;
import com.community.mapper.UserMapper;
import com.community.service.ICertificationService;
import com.community.service.INotificationService;
import com.community.service.IOrderService;
import com.community.service.IWalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IWalletService walletService;

    @Autowired
    private ICertificationService certificationService;

    @Autowired
    private INotificationService notificationService;

    /**
     * 创建订单
     */
    @Override
    @Transactional
    public Order createOrder(Long userId, String title, String description,
                            String pickupAddress, String deliveryAddress,
                            String contactPhone, BigDecimal amount) {
        // 生成订单号
        String orderNo = generateOrderNo();

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTitle(title);
        order.setDescription(description);
        order.setPickupAddress(pickupAddress);
        order.setDeliveryAddress(deliveryAddress);
        order.setContactPhone(contactPhone);
        order.setAmount(amount);
        order.setStatus(0); // 待接单

        orderMapper.insert(order);
        log.info("订单创建成功：{}", orderNo);
        
        // 发送通知
        notificationService.sendNotification(
            userId, 
            "订单发布成功", 
            "您的订单「" + title + "」已发布，等待服务者接单", 
            1, 
            order.getId()
        );
        
        return order;
    }

    /**
     * 接单
     */
    @Override
    @Transactional
    public void acceptOrder(Long orderId, Long providerId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 检查订单状态
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 不能接自己的订单
        if (order.getUserId().equals(providerId)) {
            throw new BusinessException(ResultCode.CANNOT_ACCEPT_OWN_ORDER);
        }

        // 检查服务者资质
        ProviderCertification cert = certificationService.getCertification(providerId);
        if (cert == null || cert.getStatus() != 1) {
            throw new BusinessException(ResultCode.CERT_NOT_PASSED);
        }
        if (cert.getDepositStatus() != 1) {
            throw new BusinessException(ResultCode.DEPOSIT_NOT_PAID);
        }

        // 接单
        orderMapper.acceptOrder(orderId, providerId);

        // 扣除用户余额（订单支付）
        walletService.deduct(order.getUserId(), order.getAmount(), 2, orderId, "订单支付：" + order.getTitle());

        log.info("订单接单成功：{}", order.getOrderNo());
        
        // 发送通知给发单者
        notificationService.sendNotification(
            order.getUserId(),
            "订单已被接单",
            "您的订单「" + order.getTitle() + "」已被服务者接单",
            1,
            orderId
        );
    }

    /**
     * 上传服务凭证
     */
    @Override
    public void uploadProof(Long orderId, Long providerId, String proofImages) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 检查是否是接单者
        if (!order.getProviderId().equals(providerId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 检查订单状态
        if (order.getStatus() != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        orderMapper.uploadProof(orderId, proofImages);
        log.info("服务凭证上传成功：{}", order.getOrderNo());
    }

    /**
     * 确认完成
     */
    @Override
    @Transactional
    public void confirmOrder(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 检查是否是发单者
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 检查订单状态
        if (order.getStatus() != 3) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 完成订单
        orderMapper.completeOrder(orderId);

        // 将订单金额转入服务者账户
        walletService.transfer(order.getProviderId(), order.getAmount(), orderId, "订单收入：" + order.getTitle());

        log.info("订单完成：{}", order.getOrderNo());
        
        // 发送通知给服务者
        notificationService.sendNotification(
            order.getProviderId(),
            "订单已完成",
            "您的订单「" + order.getTitle() + "」已完成，收入已到账",
            1,
            orderId
        );
    }

    /**
     * 取消订单
     */
    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 只有发单者可以取消
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 只有待接单状态可以取消
        if (order.getStatus() != 0) {
            throw new BusinessException("订单已被接单，无法取消");
        }

        // 更新订单状态为已取消
        orderMapper.updateStatus(orderId, 5);
        
        log.info("订单取消：{}", order.getOrderNo());
    }

    /**
     * 查询订单详情
     */
    @Override
    public Order getOrderById(Long orderId) {
        return orderMapper.selectById(orderId);
    }

    /**
     * 查询我发布的订单
     */
    @Override
    public List<Order> getMyOrders(Long userId) {
        return orderMapper.selectByUserId(userId);
    }

    /**
     * 查询我接的订单
     */
    @Override
    public List<Order> getMyAcceptedOrders(Long providerId) {
        return orderMapper.selectByProviderId(providerId);
    }

    /**
     * 查询可接单列表
     */
    @Override
    public List<Order> getAvailableOrders() {
        return orderMapper.selectAvailableOrders();
    }

    /**
     * 检查订单是否可以进行删除操作
     */
    @Override
    public void checkOrderDeletable(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 进行中的订单不能删除：已接单 (1)、服务中 (2)、待确认 (3)
        if (order.getStatus() == 1 || order.getStatus() == 2 || order.getStatus() == 3) {
            throw new BusinessException("订单正在进行中，无法删除");
        }

        // 已完成的订单也不能删除（保留历史记录）
        if (order.getStatus() == 4) {
            throw new BusinessException("已完成订单不能删除");
        }
    }

    /**
     * 删除订单（物理删除）
     */
    @Override
    @Transactional
    public void deleteOrder(Long orderId) {
        // 检查订单是否可删除
        checkOrderDeletable(orderId);

        orderMapper.deleteById(orderId);
        log.info("订单删除成功：{}", orderId);
    }

    /**
     * 统计用户未完成的订单数量
     */
    @Override
    public int countOngoingOrders(Long userId) {
        List<Order> orders = orderMapper.selectByUserId(userId);
        int count = 0;
        for (Order order : orders) {
            // 未完成订单：已接单 (1)、服务中 (2)、待确认 (3)、已完成 (4)
            if (order.getStatus() == 1 || order.getStatus() == 2 || 
                order.getStatus() == 3 || order.getStatus() == 4) {
                count++;
            }
        }
        return count;
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(9999));
        return "ORD" + timestamp + random;
    }

}