package com.community.controller;

import com.community.common.Result;
import com.community.dto.CertificationRequest;
import com.community.entity.ProviderCertification;
import com.community.service.ICertificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器 - RESTful风格
 */
@RestController
@RequestMapping("/api/certifications")
public class CertificationController {

    @Autowired
    private ICertificationService certificationService;

    /**
     * 提交认证
     * POST /api/certifications
     */
    @PostMapping
    public Result<?> submitCertification(HttpServletRequest request,
                                        @RequestBody CertificationRequest certRequest) {
        Long userId = (Long) request.getAttribute("userId");
        certificationService.submitCertification(userId,
                                                certRequest.getFrontUrl(),
                                                certRequest.getBackUrl());
        return Result.success("认证提交成功");
    }

    /**
     * 查询当前用户认证状态
     * GET /api/certifications/me
     */
    @GetMapping("/me")
    public Result<ProviderCertification> getMyCertification(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ProviderCertification cert = certificationService.getCertification(userId);
        return Result.success(cert);
    }

    /**
     * 缴纳保证金
     * PUT /api/certifications/me/deposit
     */
    @PutMapping("/me/deposit")
    public Result<?> payDeposit(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        certificationService.payDeposit(userId);
        return Result.success("保证金缴纳成功");
    }

}
