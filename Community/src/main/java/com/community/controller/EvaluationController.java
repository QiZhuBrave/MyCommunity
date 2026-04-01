package com.community.controller;

import com.community.common.Result;
import com.community.dto.EvaluationRequest;
import com.community.entity.Evaluation;
import com.community.service.IEvaluationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价控制器 - RESTful风格
 */
@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    @Autowired
    private IEvaluationService evaluationService;

    /**
     * 提交评价
     * POST /api/evaluations
     */
    @PostMapping
    public Result<?> submitEvaluation(HttpServletRequest request,
                                     @RequestBody EvaluationRequest evalRequest) {
        Long userId = (Long) request.getAttribute("userId");
        evaluationService.submitEvaluation(userId,
                                          evalRequest.getOrderId(),
                                          evalRequest.getRating(),
                                          evalRequest.getContent(),
                                          evalRequest.getImages());
        return Result.success("评价成功");
    }

    /**
     * 查询服务者的评价列表
     * GET /api/evaluations?providerId=xxx
     */
    @GetMapping
    public Result<List<Evaluation>> getEvaluations(@RequestParam Long providerId) {
        List<Evaluation> evaluations = evaluationService.getProviderEvaluations(providerId);
        return Result.success(evaluations);
    }

}
