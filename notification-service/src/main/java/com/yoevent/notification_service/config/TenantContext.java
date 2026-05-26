package com.yoevent.notification_service.config;

public class TenantContext {
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> superAdminBypass = new ThreadLocal<>();

    public static void setTenantId(String tenantId) {
        currentTenant.set(tenantId);
    }

    public static String getTenantId() {
        return currentTenant.get();
    }

    public static void setSuperAdminBypass(boolean bypass) {
        superAdminBypass.set(bypass);
    }

    public static boolean isSuperAdminBypass() {
        return superAdminBypass.get() != null && superAdminBypass.get();
    }

    public static void clear() {
        currentTenant.remove();
        superAdminBypass.remove();
    }
}
