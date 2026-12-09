package com.learnpath.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnpath.common.RequireRole;
import com.learnpath.common.Result;
import com.learnpath.util.JwtUtil;
import com.learnpath.util.UserContext;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * 角色权限拦截器：配合 @RequireRole 使用，防止学生调用管理接口
 */
@Component
public class RoleInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod method = (HandlerMethod) handler;
        RequireRole requireRole = method.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null || requireRole.value().length == 0) {
            return true;
        }
        String token = request.getHeader("Authorization");
        Integer role = token == null || token.isEmpty() ? null : JwtUtil.getRole(token);
        if (role == null && UserContext.getCurrentUserId() != null) {
            role = 1;
        }
        final Integer currentRole = role;
        if (currentRole != null && Arrays.stream(requireRole.value()).anyMatch(r -> r == currentRole)) {
            return true;
        }
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(403, "无权限访问该接口")));
        return false;
    }
}
