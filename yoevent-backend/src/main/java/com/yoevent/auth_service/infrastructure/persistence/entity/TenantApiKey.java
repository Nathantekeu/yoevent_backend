package com.yoevent.auth_service.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenant_api_key")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TenantApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "key_id")
    private UUID keyId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @JsonIgnore
    @Column(name = "key_hash", nullable = false, unique = true)
    private String keyHash;

    @Column(name = "key_prefix", nullable = false)
    private String keyPrefix;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "plan_tier", nullable = false)
    private String planTier;

    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;
}
