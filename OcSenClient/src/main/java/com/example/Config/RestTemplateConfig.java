package com.example.Config;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Slf4j
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getInterceptors().add((request, body, execution) -> {
            HttpServletRequest servletRequest = ((ServletRequestAttributes) RequestContextHolder
                    .currentRequestAttributes())
                    .getRequest();

            String token = null;
            if (servletRequest.getCookies() != null) {
                token = Arrays.stream(servletRequest.getCookies())
                        .filter(c -> "JWT_TOKEN".equals(c.getName()))
                        .map(Cookie::getValue)
                        .findFirst()
                        .orElse(null);
            }

            if (token != null) {
                request.getHeaders().setBearerAuth(token);
            }
            log.info("JWT_TOKEN: {}", token);
            log.info("Name: {}", SecurityContextHolder.getContext().getAuthentication().getName());
            return execution.execute(request, body);
        });


        return restTemplate;
    }
}
