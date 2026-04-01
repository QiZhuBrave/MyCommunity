package com.community.service.impl;

import com.community.entity.Notification;
import com.community.mapper.NotificationMapper;
import com.community.service.INotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息通知服务实现类
 */
@Slf4j
@Service
public class NotificationServiceImpl implements INotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 发送消息通知
     */
    @Override
    public void sendNotification(Long userId, String title, String content, Integer type, Long relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setStatus(0); // 未读
        notification.setRelatedId(relatedId);

        notificationMapper.insert(notification);
        log.info("发送通知：userId={}, title={}", userId, title);
    }

    /**
     * 查询用户的消息列表
     */
    @Override
    public List<Notification> getMyNotifications(Long userId, Integer status, Integer type, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return notificationMapper.selectByUserId(userId, status, type, offset, size);
    }

    /**
     * 统计总消息数量
     */
    @Override
    public int countTotal(Long userId, Integer status, Integer type) {
        // 简化处理，查询所有消息数（实际应该单独写一个 count SQL）
        List<Notification> all = notificationMapper.selectByUserId(userId, status, type, 0, 10000);
        return all.size();
    }

    /**
     * 统计未读消息数量
     */
    @Override
    public int countUnread(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    /**
     * 批量标记为已读
     */
    @Override
    public void markAsRead(List<Long> ids, Long userId) {
        notificationMapper.markAsRead(ids, userId);
        log.info("标记消息为已读：ids={}", ids);
    }

}
