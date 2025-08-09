package com.test.ssoclient.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.client.RestTemplate;

@Configuration
public class SsoClientConfig {

    @Autowired
    private ClientRegistrationRepository clientRegistrationRepository;


    @Autowired
    private SsoLogoutHandler ssoLogoutHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 启用OAuth2登录（SSO核心）
                .oauth2Login(Customizer.withDefaults())
                // 配置访问权限
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/").permitAll() // 首页公开
                        .anyRequest().authenticated() // 其他页面需认证
                ).logout((logout) -> logout
                        .addLogoutHandler(ssoLogoutHandler)
                        .logoutSuccessHandler(logoutSuccessHandler())
                )
                .oauth2Login(Customizer.withDefaults());

        return http.build();
    }


    public LogoutSuccessHandler logoutSuccessHandler() {
        return new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}
