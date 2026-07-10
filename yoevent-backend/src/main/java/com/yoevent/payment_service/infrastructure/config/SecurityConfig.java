package com.yoevent.payment_service.infrastructure.config;

import com.yoevent.common.security.ResourceServerJwtConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration("paymentSecurityConfig")
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(4)
    public SecurityFilterChain paymentServiceFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                ResourceServerJwtConfigurer.permitSharedPublicEndpoints(auth);
                auth.requestMatchers(
                                "/api/v1/payments/v3/api-docs",
                                "/api/v1/payments/v3/api-docs/**"
                        ).permitAll()
                    .requestMatchers("/api/v1/payments/webhook/**").permitAll()
                    .anyRequest().authenticated();
            });
        ResourceServerJwtConfigurer.applyJwt(http);
        return http.build();
    }
}
