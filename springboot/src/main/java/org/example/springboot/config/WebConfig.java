package org.example.springboot.config;

import org.example.springboot.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类 - 配置CORS跨域和拦截器
 * 实现WebMvcConfigurer接口，自定义Spring MVC配置
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 注入JWT拦截器
     */
    @Autowired
    private JwtInterceptor jwtInterceptor;

    /**
     * 配置CORS跨域访问
     * 解决前后端分离架构中的跨域问题
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                    // 对所有路径生效
                .allowedOriginPatterns("*")          // 允许所有来源（生产环境应限制具体域名）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 允许的HTTP方法
                .allowedHeaders("*")                  // 允许所有请求头
                .allowCredentials(true)               // 允许携带Cookie
                .maxAge(3600);                       // 预检请求缓存时间（秒）
    }

    /**
     * 注册JWT拦截器
     * 配置拦截路径和放行路径
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")                          // 拦截所有/api/**请求
                .excludePathPatterns("/api/user/login",              // 放行登录接口
                                     "/api/user/register");          // 放行注册接口
        // 说明：登录和注册接口是公共接口，无需认证即可访问
    }
}
