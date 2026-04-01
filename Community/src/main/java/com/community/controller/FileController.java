package com.community.controller;

import com.community.common.Result;
import com.community.common.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
public class FileController {

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.url-prefix}")
    private String urlPrefix;

    /**
     * 上传图片
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR.getCode(), "文件不能为空");
        }

        try {
            // 创建上传目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return Result.error(ResultCode.PARAM_ERROR.getCode(), "文件名无效");
            }
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + extension;

            // 保存文件
            File dest = new File(uploadPath + filename);
            file.transferTo(dest);

            // 返回访问URL
            String url = urlPrefix + filename;
            Map<String, String> result = new HashMap<>();
            result.put("url", url);

            log.info("文件上传成功：{}", url);
            return Result.success(result);

        } catch (IOException e) {
            log.error("文件上传失败：", e);
            return Result.error(ResultCode.FILE_UPLOAD_ERROR);
        }
    }

}