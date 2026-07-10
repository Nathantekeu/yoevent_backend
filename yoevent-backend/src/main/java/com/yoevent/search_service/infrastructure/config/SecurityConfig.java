package com.yoevent.search_service.infrastructure.config;

import com.yoevent.common.security.ResourceServerJwtConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Search-service security config — converted from WebFlux (@EnableWebFluxSecurity)
 * to standard servlet security for the monolith.
 * GET /api/v1/search/** is public; all other search endpoints require authentication.
 */
@Configuration("searchSecurityConfig")
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @Order(6)
    public SecurityFilterChain searchServiceFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(auth);
                auth.requestMatchers("/api/v1/search/v3/api-docs", "/api/v1/search/v3/api-docs/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/search/**").permitAll()
                    .anyRequest().authenticated();
            });
        ResourceServerJwtConfigurer.applyJwt(http);
        return http.build();
    }
}
