package com.yoevent.event_service.infrastructure.config;

import com.yoevent.common.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Activates the Hibernate {@code tenantFilter} for every persistence-adapter call
 * so that all repository queries are automatically scoped to the current tenant.
 *
 * <p>The filter is declared on the JPA entities via
 * {@code @Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")} but
 * Hibernate filters are disabled by default on each session — this aspect enables it
 * per request/unit of work.</p>
 *
 * <p>Super admins (see {@link TenantContext#isSuperAdminBypass()}) and calls with no
 * tenant in context bypass the filter, preserving cross-tenant/administrative access.</p>
 */
@Aspect
@Component
public class HibernateFilterAspect {

    private static final Logger log = LoggerFactory.getLogger(HibernateFilterAspect.class);
    private static final String FILTER_NAME = "tenantFilter";
    private static final String FILTER_PARAM = "tenant_id";

    @PersistenceContext
    private EntityManager entityManager;

    @Around("execution(* com.yoevent.event_service.infrastructure.persistence.adapter..*(..))")
    public Object enableTenantFilter(ProceedingJoinPoint joinPoint) throws Throwable {
        String tenantId = TenantContext.getTenantId();
        boolean shouldFilter = !TenantContext.isSuperAdminBypass()
                && tenantId != null
                && !tenantId.isBlank();

        if (!shouldFilter) {
            return joinPoint.proceed();
        }

        Session session;
        try {
            session = entityManager.unwrap(Session.class);
        } catch (Exception ex) {
            // No active Hibernate session for this call; nothing to filter.
            return joinPoint.proceed();
        }

        boolean enabledHere = false;
        try {
            if (session.getEnabledFilter(FILTER_NAME) == null) {
                Filter filter = session.enableFilter(FILTER_NAME);
                filter.setParameter(FILTER_PARAM, java.util.UUID.fromString(tenantId));
                enabledHere = true;
            }
            return joinPoint.proceed();
        } catch (IllegalArgumentException ex) {
            log.warn("Tenant id '{}' is not a valid UUID; skipping tenant filter", tenantId);
            return joinPoint.proceed();
        } finally {
            if (enabledHere) {
                try {
                    session.disableFilter(FILTER_NAME);
                } catch (Exception ignored) {
                    // session may already be closed; ignore
                }
            }
        }
    }
}
