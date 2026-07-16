package com.yoevent.common.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Interceptor that intercepts external developer requests (identified by X-API-Key header)
 * and enforces usage quotas per tenant based on their plan tier using Redis.
 *
 * Frontend requests (with standard Bearer JWT) are bypassed automatically.
 */
public class TenantQuotaInterceptor implements TenantQuotaEnforcer {

    private static final Logger log = LoggerFactory.getLogger(TenantQuotaInterceptor.class);
    
    private final StringRedisTemplate redisTemplate;

    public TenantQuotaInterceptor(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Default limits per plan tier.
    private static final Map<String, Long> TIER_LIMITS = Map.of(
            "FREE", 1000L,
            "BASIC", 100000L,
            "PREMIUM", 500000L,
            "MEGA", 5000000L
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String apiKey = request.getHeader("X-API-Key");
        String authHeader = request.getHeader("Authorization");

        // 1. Frontend requests via user JWT are free and skip monthly quota checks
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return true;
        }

        // 2. Developer/API requests via X-API-Key are metered and subject to quota limits
        if (apiKey != null && !apiKey.isBlank()) {
            String keyMetaKey = "apikey:" + apiKey.trim();
            Map<Object, Object> metadata = redisTemplate.opsForHash().entries(keyMetaKey);

            if (metadata.isEmpty()) {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"Invalid API Key\"}");
                return false;
            }

            String tenantId = (String) metadata.get("tenantId");
            String planTier = (String) metadata.get("planTier");

            if (tenantId == null || tenantId.isBlank()) {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"API Key metadata is missing tenantId\"}");
                return false;
            }

            // Populate TenantContext so downstream handlers and filters use correct tenant state
            TenantContext.setTenantId(tenantId);
            if (planTier != null) {
                TenantContext.setPlanTier(planTier);
            }

            // 3. Check feature-level access for this path
            String rawFeatures = (String) metadata.get("featuresEnabled");
            Set<String> enabledFeatures = (rawFeatures != null && !rawFeatures.isBlank())
                    ? Arrays.stream(rawFeatures.split(",")).map(String::trim).collect(Collectors.toSet())
                    : Set.of();

            PlanFeature requiredFeature = PlanFeature.forPath(request.getRequestURI());
            if (requiredFeature != null && !enabledFeatures.contains(requiredFeature.name())) {
                log.warn("Feature {} not available for tenant {} on {} plan", requiredFeature, tenantId, planTier);
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Feature Not Available\", \"message\": \"The " + requiredFeature.name() + " feature is not included in your current plan. Please upgrade to access it.\"}");
                return false;
            }

            // 5. Count request and check monthly quota limits
            String tier = (planTier != null) ? planTier.toUpperCase() : "FREE";
            long limit = TIER_LIMITS.getOrDefault(tier, 1000L);

            String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            String quotaKey = String.format("tenant:%s:quota:%s", tenantId, currentMonth);

            Long usage = redisTemplate.opsForValue().increment(quotaKey);
            if (usage != null && usage == 1L) {
                // Keep the monthly key alive for slightly over a month (32 days) to auto-cleanup
                redisTemplate.expire(quotaKey, 32, TimeUnit.DAYS);
            }

            if (usage != null && usage > limit) {
                log.warn("Quota exceeded for Tenant {} on {} tier. Usage: {}, Limit: {}", tenantId, tier, usage, limit);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Quota Exceeded\", \"message\": \"Monthly API request limit exceeded for your subscription tier. Please upgrade to increase limits.\"}");
                return false;
            }

            return true;
        }

        // Proceed normally for other requests (e.g. anonymous or basic endpoints)
        return true;
    }
}
