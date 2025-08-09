package com.test.ssoclient.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(name = "cloud-gateway", configuration = {OAuth2FeignInterceptor.class}, fallbackFactory = ArticleServiceFallbackFactory.class )
public interface ArticleService {

    @RequestMapping(value = "/api/hello", method = RequestMethod.GET)
    public String getArticle();
}
