package com.loopers.support.web;

import com.loopers.support.auth.Requester;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    static {
        // 쿠키로 채워지는 파라미터라 Swagger 문서에서 숨긴다
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(Requester.class);
    }
}
