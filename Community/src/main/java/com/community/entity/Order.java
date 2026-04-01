package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
public class Order implements Serializable {

    private Long id;
    private String orderNo;
    private Long userId;
    private Long providerId;
    private String title;
    private String description;
    private String pickupAddress;
    private String deliveryAddress;
    private String contactPhone;
    private BigDecimal amount;
    private Integer status;  // 0=待接单，1=已接单，2=服务中，3=待确认，4=已完成，5=已取消
    private String proofImages;  // JSON数组

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime acceptTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

}