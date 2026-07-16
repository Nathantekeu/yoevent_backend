package com.yoevent.common.tenant;

import java.util.Arrays;
import java.util.List;

/**
 * Maps plan feature flags (stored as comma-separated strings in subscription_plan.features_enabled)
 * to the API path prefixes they gate. A request to a gated path is rejected with 403
 * unless the tenant's plan includes that feature.
 */
public enum PlanFeature {

    EMAIL_CAMPAIGNS(List.of("/api/v1/emails")),
    COUPONS(List.of("/api/v1/coupons")),
    SPONSORS(List.of("/api/v1/sponsors", "/api/v1/sponsorshippackages")),
    EXHIBITORS(List.of("/api/v1/exhibitors")),
    NETWORKING(List.of("/api/v1/networking", "/api/v1/networkings")),
    CUSTOM_SECTIONS(List.of("/api/v1/event-sections")),
    POLLS_QA(List.of("/api/v1/polls", "/api/v1/qaquestions", "/api/v1/poll-responses")),
    VOLUNTEER(List.of("/api/v1/volunteer-openings")),
    ANNOUNCEMENTS(List.of("/api/v1/announcements")),
    ANALYTICS(List.of("/api/v1/analytics"));

    private final List<String> pathPrefixes;

    PlanFeature(List<String> pathPrefixes) {
        this.pathPrefixes = pathPrefixes;
    }

    /** Returns the feature that gates the given request path, or null if the path is ungated. */
    public static PlanFeature forPath(String path) {
        if (path == null) return null;
        for (PlanFeature f : values()) {
            for (String prefix : f.pathPrefixes) {
                if (path.startsWith(prefix)) return f;
            }
        }
        return null;
    }

    /** Parses a comma-separated features string (e.g. "EMAIL_CAMPAIGNS,COUPONS") into an array of names. */
    public static String[] parseNames(String featuresEnabled) {
        if (featuresEnabled == null || featuresEnabled.isBlank()) return new String[0];
        return Arrays.stream(featuresEnabled.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }
}
