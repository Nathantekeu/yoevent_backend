package com.yoevent.config;

import com.yoevent.common.security.ResourceServerJwtConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(auth);

                auth
                    // ── Swagger / OpenAPI ─────────────────────────────────────
                    .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()

                    // ── Auth service ──────────────────────────────────────────
                    // specific POST before general auth/** permitAll
                    .requestMatchers(HttpMethod.POST, "/api/v1/auth/upgrade-to-organizer").authenticated()
                    .requestMatchers("/api/v1/auth/v3/api-docs", "/api/v1/auth/v3/api-docs/**").permitAll()
                    .requestMatchers("/api/v1/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/subscriptionplans/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tenants/by-slug/**", "/api/v1/tenants/*").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tenantsettingss/domain/**").permitAll()
                    .requestMatchers("/api/v1/admin/**").hasAuthority("SCOPE_SUPER_ADMIN")
                    .requestMatchers("/api/v1/platform/**").hasAuthority("SCOPE_SUPER_ADMIN")

                    // ── Event service — specific authenticated GETs first ─────
                    .requestMatchers(HttpMethod.GET, "/api/v1/events/mine").authenticated()

                    // Event service — public GETs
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

                    // Event service — specific authenticated writes first, then public ones
                    .requestMatchers(HttpMethod.POST, "/api/v1/saved-events", "/api/v1/saved-events/**").authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/api/v1/saved-events/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/feedbacks", "/api/v1/feedbacks/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/poll-responses", "/api/v1/poll-responses/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/qaquestions", "/api/v1/qaquestions/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/sponsors", "/api/v1/sponsors/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/exhibitors", "/api/v1/exhibitors/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/events/upload-image").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/networkings", "/api/v1/networkings/**").permitAll()

                    // Ticket checkout — any authenticated user may buy a ticket,
                    // not just organizers/admins
                    .requestMatchers(HttpMethod.POST, "/api/v1/orders", "/api/v1/orders/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/orderitems", "/api/v1/orderitems/**").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/registrations", "/api/v1/registrations/**").authenticated()

                    // Order owners may cancel/update their own order (e.g. refund
                    // status, self-cancellation) — ownership enforced in OrderController
                    .requestMatchers(HttpMethod.PUT, "/api/v1/orders/**").authenticated()
                    .requestMatchers(HttpMethod.DELETE, "/api/v1/orders/**").authenticated()

                    // ── Ticketing service ─────────────────────────────────────
                    .requestMatchers("/api/v1/tickets/v3/api-docs", "/api/v1/tickets/v3/api-docs/**").permitAll()

                    // ── Payment service ───────────────────────────────────────
                    .requestMatchers("/api/v1/payments/v3/api-docs", "/api/v1/payments/v3/api-docs/**").permitAll()
                    .requestMatchers("/api/v1/payments/webhook/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/payments", "/api/v1/payments/**").authenticated()

                    // ── Notification service ──────────────────────────────────
                    .requestMatchers("/api/v1/notifications/v3/api-docs", "/api/v1/notifications/v3/api-docs/**").permitAll()

                    // Any authenticated user may update their own profile / avatar —
                    // self-only ownership is enforced in the service layer, not here.
                    .requestMatchers(HttpMethod.PUT, "/api/v1/users/*").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/v1/media/users/*/avatar").authenticated()

                    // ── Write operations require organizer/admin role ─────────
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

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${CORS_ALLOWED_ORIGINS:http://localhost:3000}") String allowedOriginsStr) {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOriginsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Tenant-Id", "X-Plan-Tier"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
