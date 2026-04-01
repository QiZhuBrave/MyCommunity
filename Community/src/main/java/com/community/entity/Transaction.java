package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易记录实体类
 */
@Data
public class Transaction implements Serializable {

    private Long id;
    private Long userId;
    private Integer type;  // 1=充值，2=订单支付，3=订单收入，4=保证金缴纳，5=保证金退还
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private Long relatedId;  // 关联ID（如订单ID）
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}