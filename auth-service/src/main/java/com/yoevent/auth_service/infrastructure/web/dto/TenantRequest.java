package com.yoevent.auth_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantRequest {
    private UUID platformId;
    private UUID planId;
    private String name;
    private String slug;
    private String logo;
    private String bannerUrl;
    private String industryType;
    private String type;
    private String status;
    private String description;
    private String websiteUrl;
    private String twitterUrl;
    private String linkedinUrl;
    private String facebookUrl;
    private String instagramUrl;
    private String primaryColor;
    private String secondaryColor;
    private String accentColor;
    private Integer attendeeCountStat;
    private Integer eventCountStat;
    private Integer partnerCountStat;
    private String faqsJson;
}