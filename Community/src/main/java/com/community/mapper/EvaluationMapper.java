package com.community.mapper;

import com.community.entity.Evaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评价Mapper接口
 */
@Mapper
public interface EvaluationMapper {

    /**
     * 插入评价
     */
    int insert(Evaluation evaluation);

    /**
     * 根据订单ID查询评价
     */
    Evaluation selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 查询服务者的评价列表
     */
    List<Evaluation> selectByProviderId(@Param("providerId") Long providerId);

}