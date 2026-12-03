package com.loopers.support.web;

import com.loopers.support.auth.RequesterArgumentResolver;
import com.loopers.support.config.ZaoneProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final ZaoneProperties properties;
    private final RequesterArgumentResolver requesterArgumentResolver;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 쿠키 인증이라 allowCredentials + 오리진 명시 (* 불가)
        registry.addMapping("/api/**")
            .allowedOrigins(properties.corsOrigins().toArray(String[]::new))
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(true)
            .maxAge(3600);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(requesterArgumentResolver);
    }
}
