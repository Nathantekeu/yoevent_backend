package com.yoevent.common.tenant;

public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_PLAN_TIER = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SUPER_ADMIN_BYPASS = new ThreadLocal<>();
    private static final ThreadLocal<java.util.Set<String>> CURRENT_ROLES = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static String getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static void setUserId(String userId) {
        CURRENT_USER_ID.set(userId);
    }

    public static String getUserId() {
        return CURRENT_USER_ID.get();
    }

    public static void setPlanTier(String planTier) {
        CURRENT_PLAN_TIER.set(planTier);
    }

    public static String getPlanTier() {
        return CURRENT_PLAN_TIER.get();
    }

    public static void setSuperAdminBypass(boolean bypass) {
        SUPER_ADMIN_BYPASS.set(bypass);
    }

    public static boolean isSuperAdminBypass() {
        return SUPER_ADMIN_BYPASS.get() != null && SUPER_ADMIN_BYPASS.get();
    }

    public static void setRoles(java.util.Set<String> roles) {
        CURRENT_ROLES.set(roles);
    }

    public static java.util.Set<String> getRoles() {
        java.util.Set<String> roles = CURRENT_ROLES.get();
        return roles != null ? roles : java.util.Collections.emptySet();
    }

    public static boolean hasRole(String role) {
        if (role == null) {
            return false;
        }
        return getRoles().contains(role.toUpperCase());
    }

    public static boolean hasAnyRole(String... roles) {
        for (String role : roles) {
            if (hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
        CURRENT_USER_ID.remove();
        CURRENT_PLAN_TIER.remove();
        SUPER_ADMIN_BYPASS.remove();
        CURRENT_ROLES.remove();
    }
}
