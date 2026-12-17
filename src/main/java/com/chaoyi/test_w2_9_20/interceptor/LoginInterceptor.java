package com.chaoyi.test_w2_9_20.interceptor;

import com.chaoyi.test_w2_9_20.pojo_enity.Result;
import com.chaoyi.test_w2_9_20.utils.JwtUtil;
import com.chaoyi.test_w2_9_20.utils.ThreadLocalUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Map;

/**
 * 登录拦截器
 * <p>
 * 作用：在请求到达 Controller 之前，验证请求头中的 JWT token。
 * 验证通过则放行，并把用户信息存入 ThreadLocal，供后续业务使用；
 * 验证失败则返回 401，拦截请求。
 * </p>
 */
@Slf4j
@Component  // 把当前拦截器注册到 Spring 容器，否则 WebConfig 无法注入它
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * 在 Controller 方法执行之前调用
     * <p>
     * 这是拦截器的核心方法，用于验证 token。
     * </p>
     *
     * @param request  当前 HTTP 请求对象，用于获取请求头
     * @param response 当前 HTTP 响应对象，用于设置状态码
     * @param handler  即将执行的 Controller 方法对象（一般用不到）
     * @return true 表示放行，false 表示拦截
     * @throws Exception 允许抛出异常
     */
    private final ObjectMapper objectMapper;

    public LoginInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 从请求头中取出名为 "Authorization" 的字段
        // 前端发请求时会带上：Authorization: Bearer eyJhbGci...
        String header = request.getHeader("Authorization");

        if (header == null || header.isBlank()) {
            log.warn("缺少 Authorization 请求头");
            writeUnauthorized(response, "未登录");
            return false;
        }

        String token = header.startsWith("Bearer ")
                ? header.substring(7).trim()
                : header.trim();
                //.trim() 去掉首尾空格，防止复制 token 时带上空格。

        // 使用 try-catch 捕获 token 验证过程中的异常
        try {
            // 调用 JwtUtil.parseToken(token) 验证 token
            // 内部会验证签名是否正确、是否过期
            // 验证通过返回 claims（用户信息），验证失败抛出异常
            Map<String, Object> claims = JwtUtil.parseToken(token);

            // 把用户信息存入当前线程的 ThreadLocal
            // 这样后续的 Controller、Service 都能通过 ThreadLocalUtil.get() 取到当前登录用户
            ThreadLocalUtil.set(claims);

            // 返回 true，表示验证通过，放行请求
            // 请求会继续走到 Controller
            return true;

        } catch (Exception e) {
            // 捕获到异常，说明 token 无效（签名不对、已过期、格式错误等）

            // 设置 HTTP 响应状态码为 401，表示未授权
            // 前端收到 401 后，通常会跳转到登录页
//            response.setStatus(401);

            // 返回 false，表示拦截请求
            // 请求不会继续走到 Controller
//            return false;
            log.warn("token 校验失败: {}", e.getMessage());
            writeUnauthorized(response, "token 无效或已过期");
            return false;
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.error(401, message));
    }

    /**
     * 在请求完全结束后调用
     * <p>
     * 用于清理资源，防止内存泄漏。
     * </p>
     *
     * @param request  当前 HTTP 请求对象
     * @param response 当前 HTTP 响应对象
     * @param handler  即将执行的 Controller 方法对象
     * @param ex       请求过程中抛出的异常（如果没有异常则为 null）
     */
    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {

        // 清除当前线程的 ThreadLocal 数据
        // 原因：Tomcat 线程池会复用线程，如果不清理，
        // 下一个请求可能拿到上一个请求的用户信息，造成数据错乱和内存泄漏
        ThreadLocalUtil.remove();
    }
}