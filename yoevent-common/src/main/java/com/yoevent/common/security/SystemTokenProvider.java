package com.yoevent.common.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class SystemTokenProvider {

    private final String secret;

    public SystemTokenProvider(@Value("${jwt.secret:defaultSecretKeyWithAtLeast256BitsLength1234567890}") String secret) {
        this.secret = secret;
    }

    public String generateSystemToken() {
        try {
            JWSSigner signer = new MACSigner(secret.getBytes());
            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject("system-internal")
                    .claim("scope", "SUPER_ADMIN")
                    .claim("tenantType", "PLATFORM")
                    .issueTime(new Date())
                    .expirationTime(new Date(System.currentTimeMillis() + 60000)) // 1 minute expiry
                    .build();

            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
            signedJWT.sign(signer);
            return signedJWT.serialize();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate system token", e);
        }
    }
}
