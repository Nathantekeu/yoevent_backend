package com.yoevent.common.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class TenantInterceptor implements HandlerInterceptor {

    public static final String TENANT_HEADER = "X-Tenant-Id";
    public static final String USER_HEADER = "X-User-Id";
    public static final String ROLES_HEADER = "X-User-Roles";
    public static final String PLAN_TIER_HEADER = "X-Plan-Tier";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String tenantId = request.getHeader(TENANT_HEADER);
        String userId = request.getHeader(USER_HEADER);
        String roles = request.getHeader(ROLES_HEADER);
        String planTier = request.getHeader(PLAN_TIER_HEADER);

        boolean isSuperAdmin = roles != null && roles.contains("SUPER_ADMIN");

        if (isSuperAdmin) {
            TenantContext.setSuperAdminBypass(true);
        } else {
            TenantContext.setSuperAdminBypass(false);
        }

        if (roles != null && !roles.isBlank()) {
            java.util.Set<String> roleSet = new java.util.HashSet<>();
            for (String r : roles.split("[,\\s]+")) {
                String trimmed = r.trim().toUpperCase();
                if (!trimmed.isEmpty()) {
                    roleSet.add(trimmed);
                }
            }
            TenantContext.setRoles(roleSet);
        }

        if (tenantId != null && !tenantId.isBlank()) {
            TenantContext.setTenantId(tenantId);
        }

        if (userId != null && !userId.isBlank()) {
            TenantContext.setUserId(userId);
        }
        if (planTier != null && !planTier.isBlank()) {
            TenantContext.setPlanTier(planTier);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        TenantContext.clear();
    }
}
