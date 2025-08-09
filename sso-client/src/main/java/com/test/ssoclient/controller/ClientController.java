package com.test.ssoclient.controller;

import com.test.ssoclient.service.ArticleService;
import com.test.ssoclient.service.ArticleServiceImp;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Comparator;
import java.util.TreeSet;

@RestController
public class ClientController {

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ArticleServiceImp articleServiceImp;

    // 首页（公开）
    @GetMapping("/")
    public String home() {
        return "欢迎访问SSO客户端！<a href='/user'>访问用户信息</a> | <a href='/resource'>访问资源服务器</a> " +
                "| <a href='/gateway'>访问网关服务器</a>";
    }

    // 登录后可访问：显示当前登录用户信息（来自认证服务器）
    @GetMapping("/user")
    public Authentication user(Authentication authentication) {
        return authentication; // 包含从认证服务器获取的用户信息
    }

    // 登录后可访问：通过access_token访问资源服务器
    @GetMapping("/resource")
    public String accessResource(OAuth2AuthenticationToken authentication) {
        // 获取当前用户的access_token
        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName()
        );
        String accessToken = authorizedClient.getAccessToken().getTokenValue();

        // 携带access_token访问资源服务器（http://localhost:8081/api/user）
        String resourceUrl = "http://127.0.0.1:8183/hello";


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + accessToken); // 核心：添加 Bearer Token

        // 2. 构造 HttpEntity（请求头 + 无请求体）
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // 3. 使用 exchange 发送 GET 请求，指定返回类型为 String
        ResponseEntity<String> response = new RestTemplate().exchange(
                resourceUrl,       // 请求地址
                HttpMethod.GET,    // 请求方法
                requestEntity,     // 包含请求头的实体
                String.class       // 响应体类型
        );
        return response.getBody().toString();
    }

    // 登录后可访问：通过access_token访问网关服务器
    @GetMapping("/gateway")
    public String accessGateway(OAuth2AuthenticationToken authentication) {
        // 获取当前用户的access_token
        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName()
        );
        String accessToken = authorizedClient.getAccessToken().getTokenValue();

        // 携带access_token访问资源服务器（http://localhost:8081/api/user）
        String resourceUrl = "http://article-service/api/hello";


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + accessToken); // 核心：添加 Bearer Token

        String article = articleServiceImp.getArticleService();

        // 2. 构造 HttpEntity（请求头 + 无请求体）
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // 3. 使用 exchange 发送 GET 请求，指定返回类型为 String
        ResponseEntity<String> response = restTemplate.exchange(
                resourceUrl,       // 请求地址
                HttpMethod.GET,    // 请求方法
                requestEntity,     // 包含请求头的实体
                String.class       // 响应体类型
        );
        return response.getBody().toString();
    }

}
