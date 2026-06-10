package com.yoevent.common.tenant;

import com.yoevent.common.exception.ForbiddenException;
import com.yoevent.common.exception.TenantAccessDeniedException;

import java.util.UUID;

public final class TenantGuard {

    private TenantGuard() {
    }

    /**
     * Fail-closed: requires a tenant in context unless super-admin bypass is active.
     */
    public static void requireTenantContext() {
        if (TenantContext.isSuperAdminBypass()) {
            return;
        }
        String ctx = TenantContext.getTenantId();
        if (ctx == null || ctx.isBlank()) {
            throw new TenantAccessDeniedException("Tenant context is required");
        }
    }

    /**
     * Ensures the authenticated tenant matches the requested tenant (fail-closed).
     */
    public static void requireTenantAccess(UUID requestedTenantId) {
        if (TenantContext.isSuperAdminBypass()) {
            return;
        }
        String ctx = TenantContext.getTenantId();
        if (ctx == null || ctx.isBlank()) {
            throw new TenantAccessDeniedException("Tenant context is required");
        }
        if (requestedTenantId == null) {
            throw new TenantAccessDeniedException("Tenant id is required");
        }
        if (!ctx.equals(requestedTenantId.toString())) {
            throw new ForbiddenException("Access denied for tenant " + requestedTenantId);
        }
    }

    public static UUID currentTenantUuid() {
        requireTenantContext();
        return UUID.fromString(TenantContext.getTenantId());
    }
}
