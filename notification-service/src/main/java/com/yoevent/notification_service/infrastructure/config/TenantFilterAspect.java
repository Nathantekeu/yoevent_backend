package com.yoevent.notification_service.infrastructure.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;
import org.springframework.stereotype.Component;
import java.util.UUID;


@Aspect
@Component
public class TenantFilterAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Around("within(@org.springframework.web.bind.annotation.RestController *)")
    public Object enableTenantFilter(ProceedingJoinPoint join_point) throws Throwable {
        if (!TenantContext.isSuperAdminBypass()) {
            String tenantId = TenantContext.getTenantId();
            if (tenantId != null && !tenantId.isBlank()) {
                try {
                    Session session = entityManager.unwrap(Session.class);
                    session.enableFilter("tenantFilter").setParameter("tenant_id", UUID.fromString(tenantId));
                } catch (Exception e) {
                    // Ignore if no hibernate session
                }
            }
        }
        return join_point.proceed();
    }
}