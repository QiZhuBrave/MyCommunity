package com.community.service.impl;

import com.community.common.BusinessException;
import com.community.common.ResultCode;
import com.community.entity.ProviderCertification;
import com.community.mapper.CertificationMapper;
import com.community.mapper.UserMapper;
import com.community.service.ICertificationService;
import com.community.service.IWalletService;
import com.community.util.EncryptUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
public class CertificationServiceImpl implements ICertificationService {

    @Autowired
    private CertificationMapper certificationMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IWalletService walletService;

    @Autowired
    private EncryptUtil encryptUtil;

    /**
     * 提交认证（调用 OCR API）
     */
    @Override
    @Transactional
    public void submitCertification(Long userId, String frontUrl, String backUrl) {
        // 检查是否已认证
        ProviderCertification existing = certificationMapper.selectByUserId(userId);
        if (existing != null && existing.getStatus() == 1) {
            throw new BusinessException(ResultCode.ALREADY_CERTIFIED);
        }

        // TODO: 调用外部OCR API识别身份证
        // 这里模拟OCR识别结果
        String realName = "张三"; // 从OCR结果获取
        String idCardNo = "110101199001011234"; // 从OCR结果获取

        // 加密身份证号
        String encryptedIdCard = encryptUtil.encrypt(idCardNo);

        ProviderCertification cert = new ProviderCertification();
        cert.setUserId(userId);
        cert.setRealName(realName);
        cert.setIdCardNo(encryptedIdCard);
        cert.setIdCardFrontUrl(frontUrl);
        cert.setIdCardBackUrl(backUrl);
        cert.setStatus(1); // 自动通过
        cert.setOcrResult("{\"name\":\"" + realName + "\",\"idCard\":\"" + idCardNo + "\"}");
        cert.setDepositStatus(0);
        cert.setDepositAmount(new BigDecimal("100.00"));

        if (existing == null) {
            certificationMapper.insert(cert);
        } else {
            certificationMapper.update(cert);
        }

        // 更新用户类型为服务者
        userMapper.updateUserType(userId, 1);

        log.info("用户认证成功：userId={}", userId);
    }

    /**
     * 缴纳保证金
     */
    @Override
    @Transactional
    public void payDeposit(Long userId) {
        ProviderCertification cert = certificationMapper.selectByUserId(userId);
        if (cert == null || cert.getStatus() != 1) {
            throw new BusinessException(ResultCode.CERT_NOT_PASSED);
        }

        if (cert.getDepositStatus() == 1) {
            throw new BusinessException("保证金已缴纳");
        }

        // 扣除保证金
        walletService.deduct(userId, cert.getDepositAmount(), 4, null, "缴纳保证金");

        // 更新保证金状态
        certificationMapper.updateDepositStatus(userId, 1);

        log.info("保证金缴纳成功：userId={}", userId);
    }

    /**
     * 查询认证信息
     */
    @Override
    public ProviderCertification getCertification(Long userId) {
        return certificationMapper.selectByUserId(userId);
    }

    @Override
    public void auditCertification(Long certificationId, Integer status, String rejectReason) {
        // 这里需要根据认证 ID 查询，但 Mapper 只有 userId 查询
        // 暂时使用 selectAll 然后过滤，实际应该添加 selectById 方法
        List<ProviderCertification> all = certificationMapper.selectAll();
        ProviderCertification cert = all.stream()
            .filter(c -> c.getId().equals(certificationId))
            .findFirst()
            .orElseThrow(() -> new BusinessException("认证记录不存在"));
        
        certificationMapper.updateStatus(cert.getUserId(), status);
    }

    @Override
    public List<ProviderCertification> getAllCertifications() {
        return certificationMapper.selectAll();
    }

}