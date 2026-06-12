package com.yoevent.common.tenant;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;

import java.util.UUID;

@Aspect
public class TenantFilterAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Before("within(@org.springframework.web.bind.annotation.RestController *) || " +
            "within(org.springframework.data.repository.Repository+) || " +
            "@annotation(org.springframework.transaction.annotation.Transactional)")
    public void enableTenantFilter() {
        if (!TenantContext.isSuperAdminBypass()) {
            String tenantId = TenantContext.getTenantId();
            if (tenantId != null && !tenantId.isBlank()) {
                try {
                    Session session = entityManager.unwrap(Session.class);
                    session.enableFilter("tenantFilter").setParameter("tenant_id", UUID.fromString(tenantId));
                } catch (Exception ignored) {
                    // No Hibernate session on this request path
                }
            }
        }
    }
}
