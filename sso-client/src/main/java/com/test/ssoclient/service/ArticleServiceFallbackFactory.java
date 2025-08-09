package com.test.ssoclient.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class ArticleServiceFallbackFactory implements FallbackFactory<ArticleService> {
    private static final Logger log = LoggerFactory.getLogger(ArticleServiceFallbackFactory.class);

    @Override
    public ArticleService create(Throwable cause) {
        return new ArticleService() {
            @Override
            public String getArticle() {

                // 可根据异常类型返回不同提示
                if (cause instanceof feign.FeignException) {
                    return "服务调用失败：网关响应异常，原因：" + cause.getMessage();
                } else if (cause instanceof java.net.UnknownHostException) {
                    return "服务调用失败：无法连接到网关，请检查网络";
                } else {
                    return "服务调用失败：" + cause.getMessage();
                }
            }
        };
    }
}
