package com.community.controller;

import com.community.common.Result;
import com.community.entity.Notification;
import com.community.service.INotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息通知控制器
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private INotificationService notificationService;

    /**
     * 查询我的消息列表
     * GET /api/notifications
     */
    @GetMapping
    public Result<Map<String, Object>> getMyNotifications(
            HttpServletRequest request,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        List<Notification> notifications = notificationService.getMyNotifications(userId, status, type, page, size);
        
        // 查询总数
        int total = notificationService.countTotal(userId, status, type);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", notifications);
        result.put("total", total);
        
        return Result.success(result);
    }

    /**
     * 统计未读消息数量
     * GET /api/notifications/unread-count
     */
    @GetMapping("/unread-count")
    public Result<Integer> countUnread(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        int count = notificationService.countUnread(userId);
        return Result.success(count);
    }

    /**
     * 批量标记为已读
     * PUT /api/notifications/read
     */
    @PutMapping("/read")
    public Result<?> markAsRead(HttpServletRequest request,
                                @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        notificationService.markAsRead(ids, userId);
        return Result.success("操作成功");
    }

}
