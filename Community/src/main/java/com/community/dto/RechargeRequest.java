package com.community.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 充值请求DTO
 */
@Data
public class RechargeRequest {
    private BigDecimal amount;
}
