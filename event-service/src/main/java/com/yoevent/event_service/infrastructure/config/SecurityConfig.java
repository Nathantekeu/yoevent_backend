package com.yoevent.event_service.infrastructure.config;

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
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(auth);
                auth.requestMatchers(HttpMethod.GET, "/api/v1/events/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/categories/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/eventcategorys/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/eventtypes/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/event-sections/**").permitAll()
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
