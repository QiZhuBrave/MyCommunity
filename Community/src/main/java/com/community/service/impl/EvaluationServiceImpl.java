package com.community.service.impl;

import com.community.common.BusinessException;
import com.community.common.ResultCode;
import com.community.entity.Evaluation;
import com.community.entity.Order;
import com.community.mapper.EvaluationMapper;
import com.community.mapper.OrderMapper;
import com.community.service.IEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评价服务实现类
 */
@Service
public class EvaluationServiceImpl implements IEvaluationService {

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 提交评价
     */
    @Override
    public void submitEvaluation(Long userId, Long orderId, Integer rating, String content, String images) {
        // 检查订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 检查是否是发单者
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 检查订单状态
        if (order.getStatus() != 4) {
            throw new BusinessException("订单未完成，无法评价");
        }

        // 检查是否已评价
        Evaluation existing = evaluationMapper.selectByOrderId(orderId);
        if (existing != null) {
            throw new BusinessException("订单已评价");
        }

        // 插入评价
        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(orderId);
        evaluation.setUserId(userId);
        evaluation.setProviderId(order.getProviderId());
        evaluation.setRating(rating);
        evaluation.setContent(content);
        evaluation.setImages(images);
        evaluationMapper.insert(evaluation);
    }

    /**
     * 查询服务者的评价列表
     */
    @Override
    public List<Evaluation> getProviderEvaluations(Long providerId) {
        return evaluationMapper.selectByProviderId(providerId);
    }

}