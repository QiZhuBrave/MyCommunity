package com.community.mapper;

import com.community.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {

    /**
     * 根据ID查询用户
     */
    User selectById(@Param("id") Long id);

    /**
     * 根据手机号查询用户
     */
    User selectByPhone(@Param("phone") String phone);

    /**
     * 根据邮箱查询用户
     */
    User selectByEmail(@Param("email") String email);

    /**
     * 插入用户
     */
    int insert(User user);

    /**
     * 更新用户信息
     */
    int update(User user);

    /**
     * 更新用户类型
     */
    int updateUserType(@Param("userId") Long userId, @Param("userType") Integer userType);

    /**
     * 更新用户余额
     */
    int updateBalance(@Param("userId") Long userId, @Param("balance") java.math.BigDecimal balance);

    /**
     * 更新用户状态
     */
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 查询所有用户（管理员）
     */
    List<User> selectAll();

    /**
     * 根据用户类型查询用户列表
     */
    List<User> selectByUserType(@Param("userType") Integer userType);

    /**
     * 删除用户
     */
    int deleteById(@Param("id") Long id);

}