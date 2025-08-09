package com.chm.book.cloud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;


@Configuration
public class ResourceServerConfig  {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        http
                // 1. 禁用所有可能干扰的机制（开发环境）
                .csrf(csrf -> csrf.disable()) // 开发环境临时禁用CSRF
                .formLogin(form -> form.disable()) // 彻底禁用表单登录


                //3. 资源服务器配置（仅保留必要的JWT验证）
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                )

                // 4. 核心授权规则（必须严格顺序）
                .authorizeExchange(auth -> auth
                        .pathMatchers("/actuator/beans", "/actuator/health").permitAll()

                        .anyExchange().authenticated()
                );

        return http.build();
    }

}
