package com.community.mapper;

import com.community.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {

    /**
     * 插入订单
     */
    int insert(Order order);

    /**
     * 根据ID查询订单
     */
    Order selectById(@Param("id") Long id);

    /**
     * 根据订单号查询订单
     */
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 查询用户发布的订单列表
     */
    List<Order> selectByUserId(@Param("userId") Long userId);

    /**
     * 查询服务者接的订单列表
     */
    List<Order> selectByProviderId(@Param("providerId") Long providerId);

    /**
     * 查询可接单列表（待接单状态）
     */
    List<Order> selectAvailableOrders();

    /**
     * 更新订单状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 接单
     */
    int acceptOrder(@Param("id") Long id, @Param("providerId") Long providerId);

    /**
     * 上传服务凭证
     */
    int uploadProof(@Param("id") Long id, @Param("proofImages") String proofImages);

    /**
     * 完成订单
     */
    int completeOrder(@Param("id") Long id);

    /**
     * 查询所有订单（管理员）
     */
    List<Order> selectAll();

    /**
     * 删除订单
     */
    int deleteById(@Param("id") Long id);

}