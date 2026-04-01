package com.community.service.impl;

import com.community.common.BusinessException;
import com.community.common.ResultCode;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.IAuthService;
import com.community.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 认证服务实现类（邮箱+密码）
 */
@Slf4j
@Service
public class AuthServiceImpl implements IAuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    /**
     * 注册
     */
    @Override
    public void register(String email, String password, String nickname) {
        if (userMapper.selectByEmail(email) != null) {
            throw new BusinessException(ResultCode.EMAIL_EXISTS);
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(PASSWORD_ENCODER.encode(password));
        user.setNickname(nickname != null && !nickname.isEmpty() ? nickname : "用户" + email.split("@")[0]);
        user.setUserType(0);
        user.setBalance(new BigDecimal("1000.00"));
        user.setStatus(0);
        userMapper.insert(user);

        log.info("新用户注册：{}", email);
    }

    /**
     * 邮箱密码登录
     */
    @Override
    public String login(String email, String password) {
        User user = userMapper.selectByEmail(email);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (!PASSWORD_ENCODER.matches(password, user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        if (user.getStatus() == 1) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        return jwtUtil.generateToken(user.getId());
    }

    /**
     * 退出登录（JWT无状态，客户端删除token即可）
     */
    @Override
    public void logout(String token) {
        // JWT无状态，服务端无需操作
    }

}
