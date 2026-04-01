package com.community.controller;

import com.community.common.Result;
import com.community.dto.UserUpdateRequest;
import com.community.entity.User;
import com.community.service.IUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器 - RESTful风格
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private IUserService userService;

    /**
     * 获取当前用户信息
     * GET /api/users/me
     */
    @GetMapping("/me")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    /**
     * 更新当前用户信息
     * PUT /api/users/me
     */
    @PutMapping("/me")
    public Result<?> updateCurrentUser(HttpServletRequest request,
                                      @RequestBody UserUpdateRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateUser(userId,
                              updateRequest.getNickname(),
                              updateRequest.getUserType());
        return Result.success("更新成功");
    }

}
