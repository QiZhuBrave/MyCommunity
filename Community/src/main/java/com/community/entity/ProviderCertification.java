package com.community.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务者认证实体类
 */
@Data
public class ProviderCertification implements Serializable {

    private Long id;
    private Long userId;
    private String realName;
    private String idCardNo;  // 加密存储
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private Integer status;  // 0=待认证，1=已认证，2=认证失败
    private String ocrResult;  // OCR识别结果JSON
    private Integer depositStatus;  // 0=未缴纳，1=已缴纳
    private BigDecimal depositAmount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

}