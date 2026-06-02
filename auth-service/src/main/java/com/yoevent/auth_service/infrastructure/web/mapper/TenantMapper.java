package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.infrastructure.web.dto.TenantRequest;
import com.yoevent.auth_service.infrastructure.web.dto.TenantResponse;


public class TenantMapper {

    public static TenantResponse toResponse(Tenant domain) {
        if (domain == null) return null;
        return TenantResponse.builder()
                .tenantId(domain.getTenantId())
                .platformId(domain.getPlatformId())
                .planId(domain.getSubscriptionPlanId())
                .name(domain.getName())
                .slug(domain.getSlug())
                .logo(domain.getLogo())
                .bannerUrl(domain.getBannerUrl())
                .industryType(domain.getIndustryType())
                .type(domain.getType())
                .status(domain.getStatus())
                .stripeAccountId(domain.getStripeAccountId())
                .stripeOnboardingComplete(domain.getStripeOnboardingComplete())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    public static Tenant toDomain(TenantRequest request) {
        if (request == null) return null;
        return Tenant.builder()
                .platformId(request.getPlatformId())
                .subscriptionPlanId(request.getPlanId())
                .name(request.getName())
                .slug(request.getSlug())
                .logo(request.getLogo())
                .bannerUrl(request.getBannerUrl())
                .industryType(request.getIndustryType())
                .type(request.getType() != null ? request.getType() : "INDIVIDUAL")
                .status(request.getStatus())
                .build();
    }
}
