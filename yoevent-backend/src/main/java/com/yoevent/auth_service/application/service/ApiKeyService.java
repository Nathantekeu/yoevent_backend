package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.auth_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.auth_service.infrastructure.persistence.entity.TenantApiKey;
import com.yoevent.auth_service.infrastructure.persistence.repository.TenantApiKeyRepository;
import com.yoevent.auth_service.infrastructure.web.dto.TenantLimitsResponse;
import com.yoevent.auth_service.domain.port.out.TenantRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyService {

    private final TenantApiKeyRepository repository;
    private final TenantRepositoryPort tenantRepository;
    private final StringRedisTemplate redisTemplate;
    private final PlanLimitService planLimitService;

    private static final int MAX_KEYS_PER_TENANT = 10;
    private static final String REDIS_PREFIX = "apikey:";

    /**
     * Generates a new API key for the tenant. Returns the raw key (shown once only).
     * Only a SHA-256 hash is persisted in Postgres; the raw key is stored in Redis
     * for fast lookup by TenantQuotaInterceptor.
     */
    @Transactional
    public String generate(UUID tenantId, String keyName) {
        tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));

        long active = repository.findByTenantIdAndRevokedFalse(tenantId).size();
        if (active >= MAX_KEYS_PER_TENANT) {
            throw new BadRequestException("Maximum of " + MAX_KEYS_PER_TENANT + " active API keys allowed.");
        }

        TenantLimitsResponse limits = planLimitService.getLimitsForTenant(tenantId);
        String planTier = limits.getPlanName();
        String featuresEnabled = limits.getFeaturesEnabled() != null
                ? String.join(",", limits.getFeaturesEnabled()) : "";

        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);
        String rawKey = "ye_live_" + Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        String hash = sha256(rawKey);
        String prefix = rawKey.substring(0, 12);

        TenantApiKey entity = TenantApiKey.builder()
                .tenantId(tenantId)
                .keyHash(hash)
                .keyPrefix(prefix)
                .name(keyName)
                .planTier(planTier)
                .revoked(false)
                .createdAt(LocalDateTime.now())
                .build();
        repository.save(entity);

        writeToRedis(rawKey, tenantId.toString(), planTier, featuresEnabled, hash);

        log.info("Generated API key '{}' for tenant {}", keyName, tenantId);
        return rawKey;
    }

    public List<TenantApiKey> listForTenant(UUID tenantId) {
        return repository.findByTenantId(tenantId);
    }

    @Transactional
    public void revoke(UUID tenantId, UUID keyId) {
        TenantApiKey key = repository.findById(keyId)
                .orElseThrow(() -> new ResourceNotFoundException("API key not found: " + keyId));
        if (!key.getTenantId().equals(tenantId)) {
            throw new BadRequestException("API key does not belong to this tenant.");
        }
        key.setRevoked(true);
        repository.save(key);

        // Remove from Redis immediately using the stored redis-key pointer
        String redisPointer = REDIS_PREFIX + "ptr:" + key.getKeyHash();
        String redisKey = redisTemplate.opsForValue().get(redisPointer);
        if (redisKey != null) {
            redisTemplate.delete(redisKey);
            redisTemplate.delete(redisPointer);
        }
        log.info("Revoked API key {} for tenant {}", keyId, tenantId);
    }

    /** Called when a tenant upgrades plan — syncs planTier and featuresEnabled in Redis for all their active keys. */
    @Transactional
    public void syncPlanTierForTenant(UUID tenantId, String newPlanTier) {
        TenantLimitsResponse limits = planLimitService.getLimitsForTenant(tenantId);
        String featuresEnabled = limits.getFeaturesEnabled() != null
                ? String.join(",", limits.getFeaturesEnabled()) : "";

        List<TenantApiKey> active = repository.findByTenantIdAndRevokedFalse(tenantId);
        for (TenantApiKey key : active) {
            String redisPointer = REDIS_PREFIX + "ptr:" + key.getKeyHash();
            String redisKey = redisTemplate.opsForValue().get(redisPointer);
            if (redisKey != null) {
                redisTemplate.opsForHash().put(redisKey, "planTier", newPlanTier);
                redisTemplate.opsForHash().put(redisKey, "featuresEnabled", featuresEnabled);
            }
            key.setPlanTier(newPlanTier);
            repository.save(key);
        }
    }

    private void writeToRedis(String rawKey, String tenantId, String planTier, String featuresEnabled, String hash) {
        String redisKey = REDIS_PREFIX + rawKey;
        redisTemplate.opsForHash().putAll(redisKey, Map.of(
                "tenantId", tenantId,
                "planTier", planTier,
                "featuresEnabled", featuresEnabled,
                "keyHash", hash
        ));
        redisTemplate.expire(redisKey, 400, TimeUnit.DAYS);

        // Pointer: hash → redis key, used for O(1) revocation
        String pointer = REDIS_PREFIX + "ptr:" + hash;
        redisTemplate.opsForValue().set(pointer, redisKey);
        redisTemplate.expire(pointer, 400, TimeUnit.DAYS);
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 unavailable", e);
        }
    }
}
