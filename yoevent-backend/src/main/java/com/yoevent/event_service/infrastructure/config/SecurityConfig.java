package com.yoevent.event_service.infrastructure.config;

import com.yoevent.common.security.ResourceServerJwtConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration("eventSecurityConfig")
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(2)
    public SecurityFilterChain eventServiceFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(auth);
                auth.requestMatchers(HttpMethod.GET, "/api/v1/events/mine").authenticated()
                    .requestMatchers(HttpMethod.GET,
                        "/api/v1/events", "/api/v1/events/**",
                        "/api/v1/categories", "/api/v1/categories/**",
                        "/api/v1/eventcategorys", "/api/v1/eventcategorys/**",
                        "/api/v1/eventtypes", "/api/v1/eventtypes/**",
                        "/api/v1/event-sections", "/api/v1/event-sections/**",
                        "/api/v1/sessions", "/api/v1/sessions/**",
                        "/api/v1/sessionspeakers", "/api/v1/sessionspeakers/**",
                        "/api/v1/sponsors", "/api/v1/sponsors/**",
                        "/api/v1/exhibitors", "/api/v1/exhibitors/**",
                        "/api/v1/tickettypes", "/api/v1/tickettypes/**",
                        "/api/v1/eventlocations", "/api/v1/eventlocations/**",
                        "/api/v1/eventschedules", "/api/v1/eventschedules/**",
                        "/api/v1/sponsorshippackages", "/api/v1/sponsorshippackages/**",
                        "/api/v1/polls", "/api/v1/polls/**",
                        "/api/v1/qaquestions", "/api/v1/qaquestions/**",
                        "/api/v1/poll-responses", "/api/v1/poll-responses/**",
                        "/api/v1/feedbacks", "/api/v1/feedbacks/**",
                        "/api/v1/announcements", "/api/v1/announcements/**",
                        "/api/v1/volunteer-openings", "/api/v1/volunteer-openings/**",
                        "/api/v1/networking", "/api/v1/networking/**",
                        "/api/v1/staff", "/api/v1/staff/**"
                    ).permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/saved-events", "/api/v1/saved-events/**").authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/api/v1/saved-events/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/feedbacks", "/api/v1/feedbacks/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/poll-responses", "/api/v1/poll-responses/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/qaquestions", "/api/v1/qaquestions/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/sponsors", "/api/v1/sponsors/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/events/upload-image").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/networkings", "/api/v1/networkings/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/**")
                        .hasAnyAuthority("SCOPE_TENANT_OWNER", "SCOPE_ADMIN", "SCOPE_ORGANIZER", "SCOPE_SUPER_ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/v1/**")
                        .hasAnyAuthority("SCOPE_TENANT_OWNER", "SCOPE_ADMIN", "SCOPE_ORGANIZER", "SCOPE_SUPER_ADMIN")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/**")
                        .hasAnyAuthority("SCOPE_TENANT_OWNER", "SCOPE_ADMIN", "SCOPE_ORGANIZER", "SCOPE_SUPER_ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/v1/**")
                        .hasAnyAuthority("SCOPE_TENANT_OWNER", "SCOPE_ADMIN", "SCOPE_ORGANIZER", "SCOPE_SUPER_ADMIN")
                    .anyRequest().authenticated();
            });
        ResourceServerJwtConfigurer.applyJwt(http);
        return http.build();
    }
}
