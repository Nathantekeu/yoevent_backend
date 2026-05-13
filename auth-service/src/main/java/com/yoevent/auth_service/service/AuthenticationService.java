package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.AuthResponse;
import com.yoevent.auth_service.dto.LoginRequest;
import com.yoevent.auth_service.entity.User;
import com.yoevent.auth_service.entity.UserRole;
import com.yoevent.auth_service.repository.UserRepository;
import com.yoevent.auth_service.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findAll().stream()
                .filter(u -> request.getEmail().equalsIgnoreCase(u.getEmail()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Invalid credentials")); // We'll change this to custom exception later

        // In a real app, use passwordEncoder.matches(request.getPassword(), user.getPasswordHash())
        // For development bootstrap, if passwordHash is "CHANGE_ME_IN_PRODUCTION", we allow any pass.
        if (!"CHANGE_ME_IN_PRODUCTION".equals(user.getPasswordHash()) && !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        // Fetch roles
        List<UserRole> userRoles = userRoleRepository.findAll().stream()
                .filter(ur -> ur.getUser().getUserId().equals(user.getUserId()))
                .collect(Collectors.toList());

        String scope = userRoles.stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.joining(" "));

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("yoevent-auth-service")
                .issuedAt(now)
                .expiresAt(now.plus(10, ChronoUnit.HOURS))
                .subject(user.getUserId().toString())
                .claim("email", user.getEmail())
                .claim("tenantId", user.getTenant() != null ? user.getTenant().getTenantId().toString() : null)
                .claim("scope", scope)
                .build();

        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();

        return AuthResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .tenantId(user.getTenant() != null ? user.getTenant().getTenantId() : null)
                .email(user.getEmail())
                .build();
    }
}
