package com.test.ssoclient.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class SsoLogoutHandler implements LogoutHandler {

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;


    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        OAuth2AuthenticationToken oAuth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;
        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                oAuth2AuthenticationToken.getAuthorizedClientRegistrationId(), authentication.getName());

        String revocationUri = authorizedClient.getClientRegistration().getProviderDetails()
                .getConfigurationMetadata().get("revocation_endpoint").toString();

        String clientId = authorizedClient.getClientRegistration().getClientId();
        String clientSecret = authorizedClient.getClientRegistration().getClientSecret();
        String accessToken = authorizedClient.getAccessToken().getTokenValue();
        String refreshToken = authorizedClient.getRefreshToken().getTokenValue();


        revokeToken(refreshToken, "refresh_token", clientId, clientSecret, revocationUri);
        revokeToken(accessToken, "access_token", clientId, clientSecret, revocationUri);

    }

    private void revokeToken(String token, String tokenTypeHint, String clientId, String clientSecret, String revocationUri) {
        // 构建请求头（包含Basic认证）
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        String auth = clientId + ":" + clientSecret;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + encodedAuth);

        // 构建请求参数
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("token", token);
        params.add("token_type_hint", tokenTypeHint);

        // 发送POST请求
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
        try {
            ResponseEntity<String> response = new RestTemplate().postForEntity(revocationUri, request, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("吊销token失败：" + response.getBody());
            }
        } catch (Exception e) {
            throw new RuntimeException("调用吊销端点失败：" + e.getMessage(), e);
        }
    }
}
