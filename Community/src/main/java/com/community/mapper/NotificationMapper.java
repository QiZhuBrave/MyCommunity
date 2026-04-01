package com.community.mapper;

import com.community.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息通知 Mapper 接口
 */
@Mapper
public interface NotificationMapper {

    /**
     * 插入消息
     */
    int insert(Notification notification);

    /**
     * 查询用户的消息列表
     */
    List<Notification> selectByUserId(@Param("userId") Long userId, 
                                      @Param("status") Integer status,
                                      @Param("type") Integer type,
                                      @Param("offset") Integer offset,
                                      @Param("limit") Integer limit);

    /**
     * 统计总消息数量
     */
    int countTotal(@Param("userId") Long userId, 
                   @Param("status") Integer status,
                   @Param("type") Integer type);

    /**
     * 统计未读消息数量
     */
    int countUnread(@Param("userId") Long userId);

    /**
     * 批量标记为已读
     */
    int markAsRead(@Param("ids") List<Long> ids, @Param("userId") Long userId);

}
