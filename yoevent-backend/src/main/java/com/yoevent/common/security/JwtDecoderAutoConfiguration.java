package com.yoevent.common.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@AutoConfiguration
@ConditionalOnClass(JwtDecoder.class)
public class JwtDecoderAutoConfiguration {

    /**
     * Primary RS256 decoder shared by all services. Uses {@code jwt.public-key} (RSA public key, PEM format).
     * Marked {@link Primary} so it wins over Spring Boot's default JwtDecoder when both are registered.
     */
    @Bean
    @Primary
    public JwtDecoder yoeventJwtDecoder(
            @Value("${jwt.public-key}") String publicKeyPem) throws Exception {
        String stripped = publicKeyPem
                .replaceAll("-----BEGIN.*?-----", "")
                .replaceAll("-----END.*?-----", "")
                .replaceAll("\\s+", "");
        byte[] keyBytes = Base64.getDecoder().decode(stripped);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        RSAPublicKey rsaPublicKey = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
        return NimbusJwtDecoder.withPublicKey(rsaPublicKey).build();
    }
}
