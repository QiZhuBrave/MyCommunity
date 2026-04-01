package com.community.service;

import com.community.entity.ProviderCertification;
import java.util.List;

/**
 * 认证服务接口
 */
public interface ICertificationService {

    /**
     * 提交认证
     */
    void submitCertification(Long userId, String frontUrl, String backUrl);

    /**
     * 缴纳保证金
     */
    void payDeposit(Long userId);

    /**
     * 查询认证信息
     */
    ProviderCertification getCertification(Long userId);

    /**
     * 审核认证
     */
    void auditCertification(Long certificationId, Integer status, String rejectReason);

    /**
     * 查询所有认证申请
     */
    List<ProviderCertification> getAllCertifications();

}
