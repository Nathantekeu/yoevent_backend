package com.yoevent.auth_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaAsset {
    private UUID assetId;
    private UUID tenantId;
    private String ownerType;
    private UUID ownerId;
    private String assetType;
    private String url;
    private String publicId;
    private String mimeType;
    private Long fileSizeBytes;
    private LocalDateTime createdAt;
}
