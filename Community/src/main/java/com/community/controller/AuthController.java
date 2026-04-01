package com.community.controller;

import com.community.common.Result;
import com.community.dto.LoginRequest;
import com.community.dto.RegisterRequest;
import com.community.service.IAuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 - RESTful风格
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private IAuthService authService;

    /**
     * 注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterRequest request) {
        authService.register(request.getEmail(), request.getPassword(), request.getNickname());
        return Result.success("注册成功");
    }

    /**
     * 登录（创建会话）
     * POST /api/auth/sessions
     */
    @PostMapping("/sessions")
    public Result<Map<String, String>> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.getEmail(), request.getPassword());
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.success(data);
    }

    /**
     * 退出登录（删除会话）
     * DELETE /api/auth/sessions
     */
    @DeleteMapping("/sessions")
    public Result<?> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null) {
            authService.logout(token);
        }
        return Result.success("退出成功");
    }

}
