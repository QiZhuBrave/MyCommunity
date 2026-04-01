package com.community.dto;

import lombok.Data;

/**
 * 更新用户信息请求DTO
 */
@Data
public class UserUpdateRequest {
    private String nickname;
    private String avatar;
    private String email;
    private Integer userType;
}
