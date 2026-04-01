package com.community.controller;

import com.community.common.Result;
import com.community.service.IStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/admin/statistics")
public class StatisticsController {

    @Autowired
    private IStatisticsService statisticsService;

    /**
     * 获取统计数据
     * GET /api/admin/statistics
     */
    @GetMapping
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> data = statisticsService.getStatistics();
        return Result.success(data);
    }

}
