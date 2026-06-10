package com.yoevent.common.tenant;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;

import java.util.UUID;

@Aspect
public class TenantFilterAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Around("within(@org.springframework.web.bind.annotation.RestController *)")
    public Object enableTenantFilter(ProceedingJoinPoint joinPoint) throws Throwable {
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
        return joinPoint.proceed();
    }
}
