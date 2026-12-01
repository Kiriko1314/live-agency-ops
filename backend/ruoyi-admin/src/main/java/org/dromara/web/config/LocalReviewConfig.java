package org.dromara.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 复核整改附件本地静态映射：/local/review/** → {user.home}/live_agency_review
 * 附件由 ReviewTaskServiceImpl 写入，离线环境下也可直接在新窗口打开。
 */
@Configuration
public class LocalReviewConfig implements WebMvcConfigurer {

    public static final String REVIEW_DIR =
        (System.getProperty("user.home") + "/live_agency_review").replace('\\', '/');

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/local/review/**")
            .addResourceLocations("file:" + REVIEW_DIR + "/");
    }
}