package com.community.service;

import com.community.entity.Notification;
import java.util.List;

/**
 * 消息通知服务接口
 */
public interface INotificationService {

    /**
     * 发送消息通知
     */
    void sendNotification(Long userId, String title, String content, Integer type, Long relatedId);

    /**
     * 查询用户的消息列表
     */
    List<Notification> getMyNotifications(Long userId, Integer status, Integer type, Integer page, Integer size);

    /**
     * 统计总消息数量
     */
    int countTotal(Long userId, Integer status, Integer type);

    /**
     * 统计未读消息数量
     */
    int countUnread(Long userId);

    /**
     * 批量标记为已读
     */
    void markAsRead(List<Long> ids, Long userId);

}
