package com.yoevent.notification_service.infrastructure.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_HEADER = "X-Tenant-Id";
    private static final String ROLES_HEADER = "X-User-Roles";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String tenantId = request.getHeader(TENANT_HEADER);
        String roles = request.getHeader(ROLES_HEADER);
        
        boolean is_super_admin = roles != null && roles.contains("SUPER_ADMIN");
        boolean is_admin_endpoint = request.getRequestURI().startsWith("/api/v1/admin/");

        if (is_super_admin && is_admin_endpoint) {
            TenantContext.setSuperAdminBypass(true);
        } else {
            TenantContext.setSuperAdminBypass(false);
            if (tenantId != null && !tenantId.isBlank()) {
                TenantContext.setTenantId(tenantId);
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContext.clear();
    }
}