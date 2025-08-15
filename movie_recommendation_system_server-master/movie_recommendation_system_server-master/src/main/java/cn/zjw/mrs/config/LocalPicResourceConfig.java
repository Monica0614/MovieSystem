package cn.zjw.mrs.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 静态资源映射配置
 */
@Configuration
public class LocalPicResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将 http://localhost:8888/moviePic/** 映射到 D:/moviePic/
        registry.addResourceHandler("/moviePic/**")
                .addResourceLocations("file:D:/moviePic/"); // 注意 file: 前缀
    }
}
