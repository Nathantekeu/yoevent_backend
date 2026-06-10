package com.yoevent.common.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.nio.charset.StandardCharsets;
import javax.crypto.spec.SecretKeySpec;

@AutoConfiguration
@ConditionalOnClass(JwtDecoder.class)
public class JwtDecoderAutoConfiguration {

    /**
     * Primary HS256 decoder shared by all services. Uses {@code jwt.secret} (same as auth token signing).
     * Marked {@link Primary} so it wins over Spring Boot's default JwtDecoder when both are registered.
     */
    @Bean
    @Primary
    public JwtDecoder yoeventJwtDecoder(
            @Value("${jwt.secret:${spring.security.oauth2.resourceserver.jwt.secret-key:${JWT_SECRET:defaultSecretKeyWithAtLeast256BitsLength1234567890}}}") String secret) {
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
