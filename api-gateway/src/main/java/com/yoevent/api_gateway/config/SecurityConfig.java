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
                    .requestMatchers(HttpMethod.GET, "/api/v1/subscriptionplans/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/search/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tenants/by-slug/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tenantsettingss/domain/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/events/mine").authenticated()
                    .requestMatchers(HttpMethod.GET, "/api/v1/events/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/categories/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/eventcategorys/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/eventtypes/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/event-sections/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tickettypes/**").permitAll()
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
