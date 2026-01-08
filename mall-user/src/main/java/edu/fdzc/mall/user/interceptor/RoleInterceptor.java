package edu.fdzc.mall.user.interceptor;

import edu.fdzc.common.annotation.RequiresRole;
import edu.fdzc.mall.user.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();

        // 检查方法或类上是否有 @RequiresRole 注解
        RequiresRole methodAnnotation = method.getAnnotation(RequiresRole.class);
        RequiresRole classAnnotation = method.getDeclaringClass().getAnnotation(RequiresRole.class);

        if (methodAnnotation == null && classAnnotation == null) {
            return true; // 没有权限注解，直接放行
        }

        // 获取需要的角色
        String[] requiredRoles = methodAnnotation != null ?
                methodAnnotation.value() : classAnnotation.value();

        // 从 session 获取当前用户
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.setStatus(401);
            response.getWriter().write("{\"code\": 401, \"message\": \"用户未登录\"}");
            return false;
        }

        // 检查用户角色是否匹配
        String userRole = currentUser.getRole();
        for (String requiredRole : requiredRoles) {
            if (requiredRole.equals(userRole)) {
                return true;
            }
        }

        response.setStatus(403);
        response.getWriter().write("{\"code\": 403, \"message\": \"权限不足\"}");
        return false;
    }
}