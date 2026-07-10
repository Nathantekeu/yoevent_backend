package com.yoevent.ticketing_service.infrastructure.config;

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

@Configuration("ticketingSecurityConfig")
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(3)
    public SecurityFilterChain ticketingServiceFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(auth);
                auth.requestMatchers(
                                "/api/v1/tickets/v3/api-docs",
                                "/api/v1/tickets/v3/api-docs/**"
                        ).permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/tickettypes", "/api/v1/tickettypes/**").permitAll()
                    .anyRequest().authenticated();
            });
        ResourceServerJwtConfigurer.applyJwt(http);
        return http.build();
    }
}
