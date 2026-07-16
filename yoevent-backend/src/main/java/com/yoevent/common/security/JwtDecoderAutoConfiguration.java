package com.yoevent.common.security;

import com.nimbusds.jwt.SignedJWT;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtDecoderAutoConfiguration {

    /**
     * Primary delegating decoder shared by all services. 
     * Uses {@code jwt.public-key} (RSA public key, PEM format) to verify RS256 tokens (from users)
     * and {@code jwt.secret} to verify HS256 tokens (from system-internal service calls).
     */
    @Bean
    @Primary
    public JwtDecoder yoeventJwtDecoder(
            @Value("${jwt.public-key}") String publicKeyPem,
            @Value("${jwt.secret:defaultSecretKeyWithAtLeast256BitsLength1234567890}") String secret,
            @Value("${services.kernel.jwks-uri:}") String jwksUri) throws Exception {

        // 1. Build Kernel RS256 Decoder (JWKS URI)
        final JwtDecoder kernelRsaDecoder = (jwksUri != null && !jwksUri.trim().isEmpty())
                ? NimbusJwtDecoder.withJwkSetUri(jwksUri).build()
                : null;

        // 2. Build Local RS256 Decoder (RSA Public Key)
        final JwtDecoder localRsaDecoder;
        if (publicKeyPem != null && !publicKeyPem.trim().isEmpty()) {
            String stripped = publicKeyPem
                    .replaceAll("-----BEGIN.*?-----", "")
                    .replaceAll("-----END.*?-----", "")
                    .replaceAll("\\s+", "");
            byte[] keyBytes = Base64.getDecoder().decode(stripped);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            RSAPublicKey rsaPublicKey = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
            localRsaDecoder = NimbusJwtDecoder.withPublicKey(rsaPublicKey).build();
        } else {
            localRsaDecoder = null;
        }

        // 3. Build HS256 Decoder (HMAC Secret Key)
        byte[] secretBytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        final JwtDecoder hmacDecoder = NimbusJwtDecoder.withSecretKey(
                new SecretKeySpec(secretBytes, "HMACSHA256")).build();

        // 4. Return Delegating Decoder
        return new JwtDecoder() {
            @Override
            public Jwt decode(String token) throws JwtException {
                try {
                    SignedJWT signedJWT = SignedJWT.parse(token);
                    String alg = signedJWT.getHeader().getAlgorithm().getName();
                    if ("HS256".equals(alg)) {
                        return hmacDecoder.decode(token);
                    } else {
                        // First try decoding with Kernel Core JWKS (external auth provider)
                        if (kernelRsaDecoder != null) {
                            try {
                                return kernelRsaDecoder.decode(token);
                            } catch (Exception e) {
                                // Fall back to local RSA decoder (local backend issued token)
                                if (localRsaDecoder != null) {
                                    return localRsaDecoder.decode(token);
                                }
                                throw e;
                            }
                        }
                        // If no JWKS, use local public key
                        if (localRsaDecoder != null) {
                            return localRsaDecoder.decode(token);
                        }
                        throw new JwtException("No RSA public key or JWKS URI configured to verify token");
                    }
                } catch (JwtException e) {
                    throw e;
                } catch (Exception e) {
                    throw new JwtException("Failed to decode token", e);
                }
            }
        };
    }
}
