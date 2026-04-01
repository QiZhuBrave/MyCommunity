package com.community.service;

import java.util.Map;

/**
 * 统计服务接口
 */
public interface IStatisticsService {

    /**
     * 获取统计数据
     * @return 统计数据 Map
     */
    Map<String, Object> getStatistics();

}
