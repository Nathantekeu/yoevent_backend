package com.yoevent.auth_service.infrastructure.config;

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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;


@Configuration("authSecurityConfig")
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain authServiceFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(authz);
                authz.requestMatchers(HttpMethod.POST, "/api/v1/auth/upgrade-to-organizer").authenticated()
                    .requestMatchers(
                            "/api/v1/auth/v3/api-docs",
                            "/api/v1/auth/v3/api-docs/**"
                    ).permitAll()
                    .requestMatchers("/api/v1/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/subscriptionplans/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tenants/by-slug/**", "/api/v1/tenants/*").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tenantsettingss/domain/**").permitAll()
                    .requestMatchers("/api/v1/admin/**").hasAuthority("SCOPE_SUPER_ADMIN")
                    .requestMatchers("/api/v1/platform/**").hasAuthority("SCOPE_SUPER_ADMIN")
                    .anyRequest().authenticated();
            });
        ResourceServerJwtConfigurer.applyJwt(http);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
