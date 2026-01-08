package edu.fdzc.mall.product.service.impl;

import edu.fdzc.common.constants.RoleConstants;
import edu.fdzc.mall.product.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpSession;

/**
 * 基于Session的用户信息服务实现
 */
@Slf4j
@Service
public class SessionUserInfoServiceImpl implements UserInfoService {

    /**
     * 获取当前Session
     */
    private HttpSession getCurrentSession() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            log.warn("无法获取当前请求上下文，可能不在Web请求线程中");
            return null;
        }

        return attributes.getRequest().getSession(false);
    }

    @Override
    public Long getCurrentUserId() {
        HttpSession session = getCurrentSession();
        if (session != null) {
            Object userId = session.getAttribute("currentUserId");
            return userId != null ? (Long) userId : null;
        }
        return null;
    }

    @Override
    public String getCurrentUserRole() {
        HttpSession session = getCurrentSession();
        if (session != null) {
            Object userRole = session.getAttribute("currentUserRole");
            return userRole != null ? (String) userRole : null;
        }
        return null;
    }

    @Override
    public String getCurrentUsername() {
        HttpSession session = getCurrentSession();
        if (session != null) {
            Object username = session.getAttribute("currentUsername");
            return username != null ? (String) username : null;
        }
        return null;
    }

    @Override
    public boolean isLoggedIn() {
        return getCurrentUserId() != null;
    }

    @Override
    public boolean isMerchant() {
        String role = getCurrentUserRole();
        return RoleConstants.MERCHANT.equals(role);
    }

    @Override
    public boolean isAdmin() {
        String role = getCurrentUserRole();
        return RoleConstants.ADMIN.equals(role);
    }
}