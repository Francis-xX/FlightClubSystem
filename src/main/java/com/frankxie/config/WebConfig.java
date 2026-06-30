package com.frankxie.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.datetime.DateFormatter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 
 * 这个配置类是我用来定制 Spring MVC 行为的地方。
 * 日期格式问题：
 *    前端传过来的日期通常是 "2024-01-15" 这种格式的字符串，
 *    我需要一个全局的日期格式化器来自动把这些字符串转换成 Java 的 Date 对象。
 *    这样就不用在每个 Controller 方法里单独处理日期转换了。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * 配置静态资源映射。
     * 当请求路径匹配 /uploads/** 时，去 uploads 目录下找对应的文件。
     * 比如请求 /uploads/avatars/photo.jpg，实际会去读取 uploads/avatars/photo.jpg 文件。
     * 
     * 我选择把上传文件放在项目目录而不是 classpath 下，是因为：
     * - 运行时动态上传的文件不应该和编译后的代码混在一起
     * - 方便备份和迁移
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
    
    /**
     * 注册自定义的格式化器。
     * 这里我加入了一个日期格式化器，它会被 Spring 用于参数绑定时的类型转换。
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatter(dateFormatter());
    }
    
    /**
     * 创建日期格式化器 Bean。
     * 统一使用 yyyy-MM-dd 格式，和前端保持一致。
     * 这个格式在国内项目中最常用，用户也容易理解。
     */
    @Bean
    public DateFormatter dateFormatter() {
        DateFormatter dateFormatter = new DateFormatter();
        dateFormatter.setPattern("yyyy-MM-dd");
        return dateFormatter;
    }
}

