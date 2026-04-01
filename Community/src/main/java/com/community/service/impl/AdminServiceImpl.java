package com.community.service.impl;

import com.community.common.BusinessException;
import com.community.entity.Admin;
import com.community.entity.Order;
import com.community.entity.ProviderCertification;
import com.community.entity.User;
import com.community.mapper.AdminMapper;
import com.community.mapper.CertificationMapper;
import com.community.mapper.OrderMapper;
import com.community.mapper.UserMapper;
import com.community.service.IAdminService;
import com.community.service.IOrderService;
import com.community.service.IUserService;
import com.community.util.JwtUtil;
import com.community.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员服务实现类
 */
@Service
public class AdminServiceImpl implements IAdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CertificationMapper certificationMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private IOrderService orderService;

    @Autowired
    private IUserService userService;

    private static final String ADMIN_TOKEN_PREFIX = "admin_token:";
    private static final int TOKEN_EXPIRE_TIME = 604800; // 7天

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 管理员登录
     */
    @Override
    public String login(String username, String password) {
        Admin admin = adminMapper.selectByUsername(username);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        // 验证密码（明文对比）
        if (!password.equals(admin.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 生成Token
        String token = jwtUtil.generateToken(admin.getId());
        redisUtil.set(ADMIN_TOKEN_PREFIX + token, admin.getId(), TOKEN_EXPIRE_TIME);

        return token;
    }

    /**
     * 查询所有用户
     */
    @Override
    public List<User> getAllUsers() {
        // 这里简化处理，实际应该分页查询
        return userMapper.selectAll();
    }

    /**
     * 查询所有订单
     */
    @Override
    public List<Order> getAllOrders() {
        return orderMapper.selectAll();
    }

    /**
     * 查询所有认证记录
     */
    @Override
    public List<ProviderCertification> getAllCertifications() {
        return certificationMapper.selectAll();
    }

    /**
     * 禁用/启用用户
     */
    @Override
    public void updateUserStatus(Long userId, Integer status) {
        userMapper.updateStatus(userId, status);
    }

    /**
     * 删除订单
     */
    @Override
    public void deleteOrder(Long orderId) {
        orderService.deleteOrder(orderId);
    }

    /**
     * 删除用户
     */
    @Override
    public void deleteUser(Long userId) {
        userService.deleteUser(userId);
    }

}