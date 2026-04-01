package com.community.dto;

import lombok.Data;

/**
 * 提交认证请求DTO
 */
@Data
public class CertificationRequest {
    private String frontUrl;
    private String backUrl;
}
