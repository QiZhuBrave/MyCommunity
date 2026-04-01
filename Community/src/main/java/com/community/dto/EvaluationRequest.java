package com.community.dto;

import lombok.Data;

/**
 * 提交评价请求DTO
 */
@Data
public class EvaluationRequest {
    private Long orderId;
    private Integer rating;
    private String content;
    private String images;
}
