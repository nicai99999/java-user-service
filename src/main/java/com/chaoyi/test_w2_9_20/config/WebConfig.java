package com.chaoyi.test_w2_9_20.config;

import com.chaoyi.test_w2_9_20.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类
 * <p>
 * 作用：注册拦截器，并设置拦截规则。
 * 告诉 Spring MVC 哪些请求需要经过拦截器，哪些请求放行。
 * </p>
 */
@Configuration  // 标记这是一个配置类，Spring 启动时会加载它
public class WebConfig implements WebMvcConfigurer {

    // 从 Spring 容器中注入 LoginInterceptor 对象
    // 因为 LoginInterceptor 上加了 @Component，容器里已经有这个对象了
    // 不能自己 new，否则拦截器内部的依赖（比如 JwtUtil）不会被注入
    @Autowired
    private LoginInterceptor loginInterceptor;

    /**
     * 注册拦截器
     * <p>
     * Spring MVC 启动时会自动调用这个方法，让你有机会注册拦截器。
     * </p>
     *
     * @param registry 拦截器注册器，用于添加拦截器和设置规则
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        // 注册登录拦截器，并设置拦截规则
        registry.addInterceptor(loginInterceptor)      // 添加拦截器
                .addPathPatterns("/**")                // 拦截所有路径
                .excludePathPatterns("/user/login",    // 排除登录接口
                        "/user/register"); // 排除注册接口
    }
}
