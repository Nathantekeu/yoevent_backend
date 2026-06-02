package com.yoevent.notification_service.infrastructure.config;


public class TenantContext {
    private static final ThreadLocal<String> current_tenant = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> super_admin_bypass = new ThreadLocal<>();

    public static void setTenantId(String tenantId) {
        current_tenant.set(tenantId);
    }

    public static String getTenantId() {
        return current_tenant.get();
    }

    public static void setSuperAdminBypass(boolean bypass) {
        super_admin_bypass.set(bypass);
    }

    public static boolean isSuperAdminBypass() {
        return super_admin_bypass.get() != null && super_admin_bypass.get();
    }

    public static void clear() {
        current_tenant.remove();
        super_admin_bypass.remove();
    }
}