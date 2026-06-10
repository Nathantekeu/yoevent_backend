package com.yoevent.common.tenant;

import com.yoevent.common.exception.ForbiddenException;
import com.yoevent.common.exception.TenantAccessDeniedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantGuardTest {

    @AfterEach
    void clear() {
        TenantContext.clear();
    }

    @Test
    void requireTenantContext_failsWhenMissing() {
        assertThrows(TenantAccessDeniedException.class, TenantGuard::requireTenantContext);
    }

    @Test
    void requireTenantAccess_failsOnMismatch() {
        TenantContext.setTenantId(UUID.randomUUID().toString());
        UUID other = UUID.randomUUID();
        assertThrows(ForbiddenException.class, () -> TenantGuard.requireTenantAccess(other));
    }

    @Test
    void requireTenantAccess_succeedsWhenMatching() {
        UUID tenantId = UUID.randomUUID();
        TenantContext.setTenantId(tenantId.toString());
        assertDoesNotThrow(() -> TenantGuard.requireTenantAccess(tenantId));
    }

    @Test
    void superAdminBypass_allowsWithoutContext() {
        TenantContext.setSuperAdminBypass(true);
        assertDoesNotThrow(() -> TenantGuard.requireTenantAccess(UUID.randomUUID()));
    }
}
