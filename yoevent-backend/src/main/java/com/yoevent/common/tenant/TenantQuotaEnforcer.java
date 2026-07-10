package com.yoevent.common.tenant;

import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Marker interface for tenant API quota enforcement, decoupling the Redis implementation 
 * from configuration signatures to prevent classloading issues in microservices without Spring Data Redis.
 */
public interface TenantQuotaEnforcer extends HandlerInterceptor {
}
