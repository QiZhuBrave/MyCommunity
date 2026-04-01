package com.community.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 短信服务（阿里云短信API）
 */
@Slf4j
@Service
public class SmsService {

    @Value("${aliyun.sms.url}")
    private String smsUrl;

    @Value("${aliyun.sms.appcode}")
    private String appCode;

    /**
     * 发送短信验证码
     */
    public void sendSms(String phone, String code) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(smsUrl);

            // 设置请求头
            httpPost.setHeader("Authorization", "APPCODE " + appCode);
            httpPost.setHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");

            // 设置请求参数
            List<NameValuePair> params = new ArrayList<>();
            params.add(new BasicNameValuePair("mobile", phone));
            params.add(new BasicNameValuePair("templateId", "908e94ccf08b4476ba6c876d13f084ad"));
            params.add(new BasicNameValuePair("smsSignId", "2e65b1bb3d054466b82f0c9d125465e2"));
            params.add(new BasicNameValuePair("param", "code:" + code + ",minute:5"));

            httpPost.setEntity(new UrlEncodedFormEntity(params, StandardCharsets.UTF_8));

            // 发送请求
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String result = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                log.info("短信发送结果：{}", result);
            }

        } catch (Exception e) {
            log.error("短信发送失败：", e);
            throw new RuntimeException("短信发送失败", e);
        }
    }

}