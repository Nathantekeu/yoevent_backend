package com.yoevent.auth_service.service;

import com.yoevent.auth_service.dto.AuthResponse;
import com.yoevent.auth_service.dto.LoginRequest;
import com.yoevent.auth_service.dto.RegisterRequest;
import com.yoevent.auth_service.entity.*;
import com.yoevent.auth_service.exception.BadRequestException;
import com.yoevent.auth_service.exception.UnauthorizedException;
import com.yoevent.auth_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final TenantRepository tenantRepository;
    private final TenantSettingsRepository tenantSettingsRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UnauthorizedException("Account is not active");
        }

        return buildAuthResponse(user);
    }

    public AuthResponse superAdminLogin(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UnauthorizedException("Account is not active");
        }

        boolean isSuperAdmin = userRoleRepository.findByUserId(user.getUserId()).stream()
                .anyMatch(ur -> "SUPER_ADMIN".equals(ur.getRole().getName()));

        if (!isSuperAdmin) {
            throw new UnauthorizedException("User is not a super admin");
        }

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }

        SubscriptionPlan freePlan = subscriptionPlanRepository.findByName("FREE")
                .orElseThrow(() -> new BadRequestException("FREE plan not configured — system not fully initialised"));

        boolean isAttendee = Boolean.TRUE.equals(request.getIsAttendee());

        Tenant tenant = null;
        if (!isAttendee && request.getWorkspaceName() != null && !request.getWorkspaceName().isBlank()) {
            String slug = slugify(request.getWorkspaceName());
            if (tenantRepository.existsBySlug(slug)) {
                slug = slug + "-" + System.currentTimeMillis();
            }
            tenant = tenantRepository.save(Tenant.builder()
                    .name(request.getWorkspaceName())
                    .slug(slug)
                    .logo(request.getLogo())
                    .bannerUrl(request.getBannerUrl())
                    .type("ORGANIZATION") // assuming workspace implies organization
                    .subscriptionPlan(freePlan)
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .build());

            tenantSettingsRepository.save(TenantSettings.builder()
                    .tenant(tenant)
                    .timezone("UTC")
                    .language("en")
                    .currency("USD")
                    .build());
        }

        String roleName = isAttendee ? "ATTENDEE" : "TENANT_OWNER";
        Role memberRole = roleRepository.findByName(roleName).orElseGet(() ->
                roleRepository.save(Role.builder()
                        .name(roleName)
                        .description(isAttendee ? "Normal user / Attendee" : "Tenant owner with full access")
                        .level(isAttendee ? "USER" : "TENANT")
                        .build()));

        User user = userRepository.save(User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .tenant(tenant)
                .status("ACTIVE")
                .emailVerified(false)
                .createdAt(LocalDateTime.now())
                .build());

        userRoleRepository.save(UserRole.builder()
                .user(user)
                .role(memberRole)
                .assignedAt(LocalDateTime.now())
                .build());

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse upgradeToOrganizer(java.util.UUID userId, String workspaceName, String type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (user.getTenant() != null) {
            throw new BadRequestException("User is already part of a tenant");
        }

        SubscriptionPlan freePlan = subscriptionPlanRepository.findByName("FREE")
                .orElseThrow(() -> new BadRequestException("FREE plan not configured"));

        String slug = slugify(workspaceName);
        if (tenantRepository.existsBySlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Tenant tenant = tenantRepository.save(Tenant.builder()
                .name(workspaceName)
                .slug(slug)
                .type(type != null ? type : "INDIVIDUAL")
                .subscriptionPlan(freePlan)
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .build());

        tenantSettingsRepository.save(TenantSettings.builder()
                .tenant(tenant)
                .timezone("UTC")
                .language("en")
                .currency("USD")
                .build());

        user.setTenant(tenant);
        userRepository.save(user);

        // Change role from ATTENDEE to TENANT_OWNER
        List<UserRole> existingRoles = userRoleRepository.findByUserId(userId);
        for (UserRole ur : existingRoles) {
            if ("ATTENDEE".equals(ur.getRole().getName())) {
                userRoleRepository.delete(ur);
            }
        }

        Role ownerRole = roleRepository.findByName("TENANT_OWNER").orElseGet(() ->
                roleRepository.save(Role.builder()
                        .name("TENANT_OWNER")
                        .description("Tenant owner with full access")
                        .level("TENANT")
                        .build()));

        userRoleRepository.save(UserRole.builder()
                .user(user)
                .role(ownerRole)
                .assignedAt(LocalDateTime.now())
                .build());

        return buildAuthResponse(user);
    }

    public AuthResponse buildAuthResponse(User user) {
        List<UserRole> userRoles = userRoleRepository.findByUserId(user.getUserId());

        String scope = userRoles.stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.joining(" "));

        String planTier = "FREE";
        if (user.getTenant() != null && user.getTenant().getSubscriptionPlan() != null) {
            planTier = user.getTenant().getSubscriptionPlan().getName();
        }

        Instant now = Instant.now();
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .issuer("yoevent-auth-service")
                .issuedAt(now)
                .expiresAt(now.plus(10, ChronoUnit.HOURS))
                .subject(user.getUserId().toString())
                .claim("email", user.getEmail())
                .claim("planTier", planTier)
                .claim("scope", scope);

        if (user.getTenant() != null) {
            builder.claim("tenantId", user.getTenant().getTenantId().toString());
            if (user.getTenant().getType() != null) {
                builder.claim("tenantType", user.getTenant().getType());
            }
        }

        JwtClaimsSet claims = builder.build();

        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();

        return AuthResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .tenantId(user.getTenant() != null ? user.getTenant().getTenantId() : null)
                .email(user.getEmail())
                .build();
    }

    private String slugify(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
