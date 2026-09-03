package com.ecommerce.dailyhealth.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 개발 편의용: localhost 외에 LAN IP·Cloudflare 터널 등 다른 origin으로 접속했을 때도
        // (특히 GET과 달리 브라우저가 Origin 헤더를 실어 보내는 POST/PATCH 등에서) CORS 403이
        // 나지 않도록 패턴을 넓게 허용함. 운영 배포 시에는 실제 도메인으로 좁혀야 함.
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
