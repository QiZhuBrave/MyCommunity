package com.community.service.impl;

import com.community.entity.Order;
import com.community.mapper.CertificationMapper;
import com.community.mapper.OrderMapper;
import com.community.mapper.UserMapper;
import com.community.service.IStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements IStatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CertificationMapper certificationMapper;

    /**
     * 获取统计数据
     */
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 用户统计
        statistics.put("totalUsers", userMapper.selectAll().size());
        statistics.put("normalUsers", userMapper.selectByUserType(0).size());
        statistics.put("providers", userMapper.selectByUserType(1).size());

        // 订单统计
        var allOrders = orderMapper.selectAll();
        statistics.put("totalOrders", allOrders.size());
        statistics.put("pendingOrders", countByStatus(allOrders, 0));
        statistics.put("acceptedOrders", countByStatus(allOrders, 1));
        statistics.put("servicingOrders", countByStatus(allOrders, 2));
        statistics.put("waitingConfirmOrders", countByStatus(allOrders, 3));
        statistics.put("completedOrders", countByStatus(allOrders, 4));
        statistics.put("cancelledOrders", countByStatus(allOrders, 5));

        // 认证统计
        var allCerts = certificationMapper.selectAll();
        statistics.put("certifiedProviders", (int) allCerts.stream()
            .filter(c -> c.getStatus() == 1 && c.getDepositStatus() == 1)
            .count());

        return statistics;
    }

    private long countByStatus(List<Order> orders, int status) {
        return orders.stream()
            .filter(o -> o.getStatus() == status)
            .count();
    }

}
