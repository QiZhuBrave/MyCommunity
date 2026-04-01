package com.community.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单请求DTO
 */
@Data
public class OrderCreateRequest {
    private String title;
    private String description;
    private String pickupAddress;
    private String deliveryAddress;
    private String contactPhone;
    private BigDecimal amount;
}
