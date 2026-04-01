package com.community.service;

/**
 * 认证服务接口
 */
public interface IAuthService {

    /**
     * 注册
     */
    void register(String email, String password, String nickname);

    /**
     * 邮箱密码登录
     */
    String login(String email, String password);

    /**
     * 退出登录
     */
    void logout(String token);

}
