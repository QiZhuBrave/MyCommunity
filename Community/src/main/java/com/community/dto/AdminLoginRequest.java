package com.community.dto;

import lombok.Data;

/**
 * 管理员登录请求DTO
 */
@Data
public class AdminLoginRequest {
    private String username;
    private String password;
}
