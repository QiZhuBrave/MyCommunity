package com.community;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 社区便民服务系统 - 主启动类
 */
@SpringBootApplication
@MapperScan("com.community.mapper")
public class CommunityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommunityServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("社区便民服务系统启动成功！");
        System.out.println("接口文档地址：http://localhost:8080/");
        System.out.println("========================================");
    }

}