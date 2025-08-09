package com.test.ssoclient.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ArticleServiceImp {


    @Autowired
    private ArticleService articleService;

    @CircuitBreaker(name = "cloud-gateway", fallbackMethod = "getArticleFallback")
    public String getArticleService() {
        return articleService.getArticle();
    }

    // 降级方法：必须与原方法返回值一致，参数可添加Throwable接收异常
    public String getArticleFallback(Throwable e) {
        // 根据异常类型返回不同降级结果
        if (e instanceof feign.FeignException.ServiceUnavailable) {
            return "降级提示：服务暂时不可用（503）";
        } else if (e instanceof java.net.ConnectException) {
            return "降级提示：无法连接到服务";
        } else {
            return "降级提示：调用失败，原因：" + e.getMessage();
        }
    }
}
