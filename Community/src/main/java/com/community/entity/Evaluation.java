package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评价实体类
 */
@Data
public class Evaluation implements Serializable {

    private Long id;
    private Long orderId;
    private Long userId;
    private Long providerId;
    private Integer rating;  // 1-5星
    private String content;
    private String images;  // JSON数组

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}