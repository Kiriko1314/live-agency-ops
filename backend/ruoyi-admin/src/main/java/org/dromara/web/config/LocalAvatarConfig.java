package org.dromara.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 本地头像静态资源映射
 * SysProfileController 把头像写入 {user.home}/live_agency_avatar，
 * 本类把 /local/avatar/** 映射到该目录（前端经 /dev-api 代理访问）。
 */
@Configuration
public class LocalAvatarConfig implements WebMvcConfigurer {

    public static final String AVATAR_DIR =
        (System.getProperty("user.home") + "/live_agency_avatar").replace('\\', '/');

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/local/avatar/**")
            .addResourceLocations("file:" + AVATAR_DIR + "/");
    }
}
