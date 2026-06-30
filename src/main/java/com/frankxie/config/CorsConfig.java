package com.frankxie.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 允许的前端源地址。Vue 的 Vite 开发服务器默认端口是 5173，
        // 如果这个端口被占用，Vite 会自动尝试 5174、5175，所以我把这几个都加上了
        config.addAllowedOrigin("http://localhost:5173");
        config.addAllowedOrigin("http://localhost:5174");
        config.addAllowedOrigin("http://localhost:5175");
        config.addAllowedOrigin("http://localhost:8080");

        // 允许前端携带任意请求头，包括我自定义的 Authorization 头（用于传递 JWT Token）
        config.addAllowedHeader("*");

        // 允许所有 HTTP 方法：GET、POST、PUT、DELETE 等，省得以后每加一种方法都要回来改配置
        config.addAllowedMethod("*");

        // 允许携带 Cookie 和认证信息。登录状态的保持依赖于此。
        // 注意：一旦开启了 allowCredentials，allowedOrigins 就不能用通配符 "*"，必须明确列出
        config.setAllowCredentials(true);

        // 预检请求（OPTIONS）的缓存时间设为 1 小时。
        // 这样浏览器在一小时内不会重复发送预检请求，减少不必要的网络开销
        config.setMaxAge(3600L);

        // 对所有路径生效
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
