package com.community.service;

import com.community.entity.Evaluation;
import java.util.List;

/**
 * 评价服务接口
 */
public interface IEvaluationService {

    /**
     * 提交评价
     */
    void submitEvaluation(Long userId, Long orderId, Integer rating, String content, String images);

    /**
     * 查询服务者的评价列表
     */
    List<Evaluation> getProviderEvaluations(Long providerId);

}
