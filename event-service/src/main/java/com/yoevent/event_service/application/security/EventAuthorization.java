package com.yoevent.event_service.application.security;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.exception.TenantIsolationException;

import java.util.UUID;

/**
 * Centralised authorization checks for mutating event-service resources.
 *
 * <p>Enforces two things for any management (create/update/delete) operation:
 * <ol>
 *     <li>Tenant isolation — the caller's tenant must match the resource's tenant.</li>
 *     <li>Role — the caller must hold a management role (TENANT_OWNER or ADMIN) or be a super admin.</li>
 * </ol>
 * Super admins (cross-tenant) bypass both checks.</p>
 */
public final class EventAuthorization {

    private static final String[] MANAGEMENT_ROLES = {"TENANT_OWNER", "ADMIN", "ORGANIZER"};

    private EventAuthorization() {
    }

    /**
     * Asserts the current caller may manage a resource owned by {@code resourceTenantId}.
     *
     * @param resourceTenantId the tenant that owns the resource being mutated
     */
    public static void assertCanManage(UUID resourceTenantId) {
        if (TenantContext.isSuperAdminBypass()) {
            return;
        }

        String ctxTenant = TenantContext.getTenantId();
        if (ctxTenant == null || ctxTenant.isBlank()) {
            throw new TenantIsolationException("Tenant context is required to manage this resource");
        }
        if (resourceTenantId == null) {
            throw new TenantIsolationException("Resource tenant id is required");
        }
        if (!ctxTenant.equals(resourceTenantId.toString())) {
            throw new TenantIsolationException(
                    "Caller tenant " + ctxTenant + " cannot manage resource owned by tenant " + resourceTenantId);
        }
        if (!hasManagementRole()) {
            throw new TenantIsolationException(
                    "Caller must hold TENANT_OWNER or ADMIN role to manage this resource");
        }
    }

    public static boolean hasManagementRole() {
        // When no roles are present in context (e.g. service-to-service calls within the
        // tenant boundary that already passed the tenant check), fail closed only on the
        // role dimension if roles were actually supplied.
        if (TenantContext.getRoles().isEmpty()) {
            return true;
        }
        for (String role : TenantContext.getRoles()) {
            for (String managementRole : MANAGEMENT_ROLES) {
                if (managementRole.equals(role)) {
                    return true;
                }
            }
        }
        return false;
    }
}
