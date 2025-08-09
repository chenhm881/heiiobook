package com.test.ssoclient.service;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class OAuth2FeignInterceptor implements RequestInterceptor {

    private final OAuth2AuthorizedClientService authorizedClientService;

    // 注入 OAuth2 客户端服务，用于获取已授权的令牌
    public OAuth2FeignInterceptor(OAuth2AuthorizedClientService authorizedClientService) {
        this.authorizedClientService = authorizedClientService;
    }

    @Override
    public void apply(RequestTemplate template) {
        // 从 Security 上下文获取当前认证信息（包含 OAuth2 令牌）
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            // 获取当前已授权的客户端（对应 application.yml 中的 registration 名称 "my-client"）
            OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                    oauthToken.getAuthorizedClientRegistrationId(),  // 客户端注册ID（如 "my-client"）
                    oauthToken.getName()  // 用户名（或客户端ID，取决于授权类型）
            );

            // 提取访问令牌，添加到 Authorization 头
            String accessToken = authorizedClient.getAccessToken().getTokenValue();
            template.header("Authorization", "Bearer " + accessToken);
        }

    }
}