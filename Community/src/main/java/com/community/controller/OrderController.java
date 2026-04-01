package com.community.controller;

import com.community.common.Result;
import com.community.dto.OrderCreateRequest;
import com.community.dto.OrderProofRequest;
import com.community.entity.Order;
import com.community.service.IOrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器 - RESTful风格
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private IOrderService orderService;

    /**
     * 创建订单
     * POST /api/orders
     */
    @PostMapping
    public Result<Order> createOrder(HttpServletRequest request,
                                    @RequestBody OrderCreateRequest orderRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Order order = orderService.createOrder(
            userId,
            orderRequest.getTitle(),
            orderRequest.getDescription(),
            orderRequest.getPickupAddress(),
            orderRequest.getDeliveryAddress(),
            orderRequest.getContactPhone(),
            orderRequest.getAmount()
        );
        return Result.success(order);
    }

    /**
     * 查询订单详情
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public Result<Order> getOrder(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return Result.success(order);
    }

    /**
     * 查询订单列表
     * GET /api/orders?type=my|accepted|available
     */
    @GetMapping
    public Result<List<Order>> getOrders(HttpServletRequest request,
                                        @RequestParam(required = false) String type) {
        Long userId = (Long) request.getAttribute("userId");
        List<Order> orders;

        if ("accepted".equals(type)) {
            // 我接的订单
            orders = orderService.getMyAcceptedOrders(userId);
        } else if ("available".equals(type)) {
            // 可接单列表
            orders = orderService.getAvailableOrders();
        } else {
            // 我发布的订单（默认）
            orders = orderService.getMyOrders(userId);
        }

        return Result.success(orders);
    }

    /**
     * 接单
     * PUT /api/orders/{id}/accept
     */
    @PutMapping("/{id}/accept")
    public Result<?> acceptOrder(HttpServletRequest request, @PathVariable Long id) {
        Long providerId = (Long) request.getAttribute("userId");
        orderService.acceptOrder(id, providerId);
        return Result.success("接单成功");
    }

    /**
     * 上传服务凭证
     * PUT /api/orders/{id}/proof
     */
    @PutMapping("/{id}/proof")
    public Result<?> uploadProof(HttpServletRequest request,
                                @PathVariable Long id,
                                @RequestBody OrderProofRequest proofRequest) {
        Long providerId = (Long) request.getAttribute("userId");
        orderService.uploadProof(id, providerId, proofRequest.getProofImages());
        return Result.success("凭证上传成功");
    }

    /**
     * 确认完成
     * PUT /api/orders/{id}/complete
     */
    @PutMapping("/{id}/complete")
    public Result<?> completeOrder(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.confirmOrder(id, userId);
        return Result.success("订单已完成");
    }

    /**
     * 取消订单
     * DELETE /api/orders/{id}
     */
    @DeleteMapping("/{id}")
    public Result<?> cancelOrder(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancelOrder(id, userId);
        return Result.success("订单已取消");
    }

}
