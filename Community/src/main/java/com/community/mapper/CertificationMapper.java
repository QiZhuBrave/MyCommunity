package com.community.mapper;

import com.community.entity.ProviderCertification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 认证Mapper接口
 */
@Mapper
public interface CertificationMapper {

    /**
     * 插入认证信息
     */
    int insert(ProviderCertification certification);

    /**
     * 根据用户ID查询认证信息
     */
    ProviderCertification selectByUserId(@Param("userId") Long userId);

    /**
     * 更新认证状态
     */
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 更新保证金状态
     */
    int updateDepositStatus(@Param("userId") Long userId, @Param("depositStatus") Integer depositStatus);

    /**
     * 更新认证信息
     */
    int update(ProviderCertification certification);

    /**
     * 查询所有认证记录（管理员）
     */
    List<ProviderCertification> selectAll();

}