package com.yoevent.api_gateway.config;

import com.yoevent.common.security.ResourceServerJwtConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(auth);
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/upgrade-to-organizer").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/events/mine").authenticated()
                    .requestMatchers(HttpMethod.GET,
                        "/api/v1/subscriptionplans", "/api/v1/subscriptionplans/**",
                        "/api/v1/search", "/api/v1/search/**",
                        "/api/v1/tenants/by-slug/**",
                        "/api/v1/tenants/*",
                        "/api/v1/tenantsettingss/domain/**",
                        "/api/v1/events", "/api/v1/events/**",
                        "/api/v1/categories", "/api/v1/categories/**",
                        "/api/v1/eventcategorys", "/api/v1/eventcategorys/**",
                        "/api/v1/eventtypes", "/api/v1/eventtypes/**",
                        "/api/v1/event-sections", "/api/v1/event-sections/**",
                        "/api/v1/tickettypes", "/api/v1/tickettypes/**",
                        "/api/v1/eventlocations", "/api/v1/eventlocations/**",
                        "/api/v1/sessions", "/api/v1/sessions/**",
                        "/api/v1/sessionspeakers", "/api/v1/sessionspeakers/**",
                        "/api/v1/sponsors", "/api/v1/sponsors/**",
                        "/api/v1/exhibitors", "/api/v1/exhibitors/**",
                        "/api/v1/eventschedules", "/api/v1/eventschedules/**",
                        "/api/v1/sponsorshippackages", "/api/v1/sponsorshippackages/**",
                        "/api/v1/polls", "/api/v1/polls/**",
                        "/api/v1/qaquestions", "/api/v1/qaquestions/**",
                        "/api/v1/poll-responses", "/api/v1/poll-responses/**",
                        "/api/v1/feedbacks", "/api/v1/feedbacks/**",
                        "/api/v1/announcements", "/api/v1/announcements/**",
                        "/api/v1/volunteer-openings", "/api/v1/volunteer-openings/**",
                        "/api/v1/networking", "/api/v1/networking/**",
                        "/api/v1/networkings", "/api/v1/networkings/**",
                        "/api/v1/staff", "/api/v1/staff/**"
                    ).permitAll()
                    .requestMatchers("/api/v1/payments/webhook/**").permitAll()
                    .requestMatchers(
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/api/v1/auth/v3/api-docs",
                            "/api/v1/auth/v3/api-docs/**",
                            "/api/v1/events/v3/api-docs",
                            "/api/v1/events/v3/api-docs/**",
                            "/api/v1/tickets/v3/api-docs",
                            "/api/v1/tickets/v3/api-docs/**",
                            "/api/v1/payments/v3/api-docs",
                            "/api/v1/payments/v3/api-docs/**",
                            "/api/v1/notifications/v3/api-docs",
                            "/api/v1/notifications/v3/api-docs/**",
                            "/api/v1/search/v3/api-docs",
                            "/api/v1/search/v3/api-docs/**"
                    ).permitAll()
                    .anyRequest().authenticated();
            });
        ResourceServerJwtConfigurer.applyJwt(http);
        return http.build();
    }
}
