package com.community.dto;

import lombok.Data;

/**
 * 注册请求DTO
 */
@Data
public class RegisterRequest {
    private String email;
    private String password;
    private String nickname;
}
