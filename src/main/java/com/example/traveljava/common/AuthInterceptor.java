package com.example.traveljava.common;

import com.example.traveljava.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：受保护接口进 Controller 前先验 token，不合法直接返回 401
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 浏览器跨域的 OPTIONS 预检请求不携带 token，必须放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        // 前端约定请求头格式：Authorization: Bearer <token>
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉 "Bearer " 前缀
        }

        try {
            String username = jwtUtils.parseUsername(token);
            // 验证通过：把用户名挂到本次请求上，后面的 Controller 可以 request.getAttribute 取用
            request.setAttribute("username", username);
            return true;
        } catch (Exception e) {
            // token 缺失/过期/被篡改：返回 401，前端拦截器据此跳登录页
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"code\":401,\"message\":\"未登录或登录已过期\"}");
            return false;
        }
    }
}
