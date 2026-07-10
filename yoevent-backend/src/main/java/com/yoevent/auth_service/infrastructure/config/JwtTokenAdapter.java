package com.yoevent.auth_service.infrastructure.config;

import com.yoevent.auth_service.domain.model.Tenant;
import com.yoevent.auth_service.domain.model.User;
import com.yoevent.auth_service.domain.port.out.TokenPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtTokenAdapter implements TokenPort {

    private final JwtEncoder jwtEncoder;

    @Override
    public String generateToken(User user, Tenant tenant, List<String> roleNames) {
        String scope = String.join(" ", roleNames);
        String planTier = tenant != null && tenant.getSubscriptionPlanName() != null
                ? tenant.getSubscriptionPlanName()
                : "FREE";

        Instant now = Instant.now();
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .issuer("yoevent-auth-service")
                .issuedAt(now)
                .expiresAt(now.plus(10, ChronoUnit.HOURS))
                .subject(user.getUserId().toString())
                .claim("email", user.getEmail())
                .claim("planTier", planTier)
                .claim("scope", scope);

        if (tenant != null) {
            builder.claim("tenantId", tenant.getTenantId().toString());
            if (tenant.getType() != null) {
                builder.claim("tenantType", tenant.getType());
            }
        }

        JwsHeader jwsHeader = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, builder.build())).getTokenValue();
    }
}
