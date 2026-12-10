package com.imghub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 接口文档：启动后访问 /swagger-ui.html 查看。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI imghubOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("ImgHub 图片素材站 API")
                .description("前台浏览 / 用户注册登录 / 多规格下载 / 后台管理与 Pexels 同步接口")
                .version("1.0.0")
                .license(new License().name("MIT")));
    }
}