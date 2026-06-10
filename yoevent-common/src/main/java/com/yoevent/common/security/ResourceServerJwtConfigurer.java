package com.yoevent.common.security;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

public final class ResourceServerJwtConfigurer {

    private ResourceServerJwtConfigurer() {
    }

    public static void applyJwt(HttpSecurity http) throws Exception {
        http.oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(new JwtClaimAuthenticationConverter())));
    }

    /**
     * Default public endpoints shared across microservices (extend per service).
     */
    public static void permitSharedPublicEndpoints(
            AuthorizeHttpRequestsConfigurer<?>.AuthorizationManagerRequestMatcherRegistry auth) {
        auth.requestMatchers(
                "/actuator/health",
                "/actuator/info",
                "/error",
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs/**"
        ).permitAll();
    }
}
