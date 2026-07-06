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
public class Tenant {
    private UUID tenantId;
    private UUID platformId;
    private UUID subscriptionPlanId;
    private String subscriptionPlanName;
    private String name;
    private String slug;
    private String logo;
    private String bannerUrl;
    private String industryType;
    private String type;
    private String status;
    private String stripeAccountId;
    private Boolean stripeOnboardingComplete;
    private LocalDateTime createdAt;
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
