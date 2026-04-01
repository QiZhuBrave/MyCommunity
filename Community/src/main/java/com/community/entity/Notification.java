package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息通知实体类
 */
@Data
public class Notification implements Serializable {

    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type;  // 1=订单通知，2=系统通知，3=钱包通知
    private Integer status;  // 0=未读，1=已读
    private Long relatedId;  // 关联 ID（如订单 ID）

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}
