package com.billiard.interceptor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 权限拦截器 - 从请求头中获取用户信息并注入到请求属性中
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取用户信息（前端会在请求头中传递）
        String userInfo = request.getHeader("X-User-Info");
        
        if (userInfo != null && !userInfo.isEmpty()) {
            try {
                // 解析用户信息（JSON格式）
                JSONObject json = JSON.parseObject(userInfo);
                request.setAttribute("userId", json.getLong("id"));
                request.setAttribute("role", json.getString("role"));
            } catch (Exception e) {
                // JSON解析失败，不设置属性
            }
        }
        
        return true;
    }
}
