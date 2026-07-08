package com.yoevent.auth_service.application.service;

import com.yoevent.auth_service.domain.model.*;
import com.yoevent.auth_service.domain.port.in.AuthUseCase;
import com.yoevent.auth_service.domain.port.out.*;
import com.yoevent.auth_service.infrastructure.exception.BadRequestException;
import com.yoevent.auth_service.infrastructure.exception.UnauthorizedException;
import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.events.TenantDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AuthenticationService implements AuthUseCase {

    private final UserRepositoryPort userRepository;
    private final UserRoleRepositoryPort userRoleRepository;
    private final RoleRepositoryPort roleRepository;
    private final TenantRepositoryPort tenantRepository;
    private final TenantSettingsRepositoryPort tenantSettingsRepository;
    private final SubscriptionPlanRepositoryPort subscriptionPlanRepository;
    private final MediaRepositoryPort mediaRepository;
    private final TokenPort tokenPort;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public AuthResult login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UnauthorizedException("Account is not active");
        }
        return buildAuthResult(user);
    }

    @Override
    public AuthResult superAdminLogin(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UnauthorizedException("Account is not active");
        }

        boolean isSuperAdmin = userRoleRepository.findByUserId(user.getUserId()).stream()
                .anyMatch(ur -> "SUPER_ADMIN".equals(ur.getRoleName()));
        if (!isSuperAdmin) {
            throw new UnauthorizedException("User is not a super admin");
        }
        return buildAuthResult(user);
    }

    @Override
    @Transactional
    public AuthResult register(RegisterCommand command) {
        if (userRepository.existsByEmail(command.getEmail())) {
            throw new BadRequestException("Email already in use");
        }

        SubscriptionPlan freePlan = subscriptionPlanRepository.findByName("FREE")
                .orElseThrow(() -> new BadRequestException("FREE plan not configured"));

        boolean isAttendee = Boolean.TRUE.equals(command.getIsAttendee());

        Tenant tenant = null;
        if (!isAttendee && command.getWorkspaceName() != null && !command.getWorkspaceName().isBlank()) {
            String slug = slugify(command.getWorkspaceName());
            if (tenantRepository.existsBySlug(slug)) {
                slug = slug + "-" + System.currentTimeMillis();
            }
            tenant = tenantRepository.save(Tenant.builder()
                    .name(command.getWorkspaceName())
                    .slug(slug)
                    .logo(command.getLogo())
                    .bannerUrl(command.getBannerUrl())
                    .type(command.getType() != null && !command.getType().isBlank() ? command.getType() : "INDIVIDUAL")
                    .subscriptionPlanId(freePlan.getPlanId())
                    .subscriptionPlanName(freePlan.getName())
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .build());

            tenantSettingsRepository.save(TenantSettings.builder()
                    .tenantId(tenant.getTenantId())
                    .timezone("UTC")
                    .language("en")
                    .currency("USD")
                    .build());
        }

        final UUID tenantId = tenant != null ? tenant.getTenantId() : null;
        String roleName = isAttendee ? "ATTENDEE" : "TENANT_OWNER";
        Role role = roleRepository.findByName(roleName).orElseGet(() ->
                roleRepository.save(Role.builder()
                        .name(roleName)
                        .description(isAttendee ? "Normal user / Attendee" : "Tenant owner with full access")
                        .level(isAttendee ? "USER" : "TENANT")
                        .tenantId(tenantId)
                        .build()));

        User user = userRepository.save(User.builder()
                .firstName(command.getFirstName())
                .lastName(command.getLastName())
                .email(command.getEmail())
                .phone(command.getPhone())
                .passwordHash(passwordEncoder.encode(command.getPassword()))
                .tenantId(tenantId)
                .status("ACTIVE")
                .emailVerified(false)
                .createdAt(LocalDateTime.now())
                .build());

        userRoleRepository.save(UserRole.builder()
                .userId(user.getUserId())
                .roleId(role.getRoleId())
                .roleName(role.getName())
                .tenantId(tenantId)
                .assignedAt(LocalDateTime.now())
                .build());

        return buildAuthResult(user);
    }

    @Override
    @Transactional
    public AuthResult upgradeToOrganizer(UUID userId, String workspaceName, String type, String planName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (user.getTenantId() != null) {
            throw new BadRequestException("User is already part of a tenant");
        }

        String resolvedPlan = (planName != null && !planName.isBlank()) ? planName.toUpperCase() : "FREE";
        SubscriptionPlan freePlan = subscriptionPlanRepository.findByName(resolvedPlan)
                .orElseGet(() -> subscriptionPlanRepository.findByName("FREE")
                        .orElseThrow(() -> new BadRequestException("FREE plan not configured")));

        String slug = slugify(workspaceName);
        if (tenantRepository.existsBySlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Tenant tenant = tenantRepository.save(Tenant.builder()
                .name(workspaceName)
                .slug(slug)
                .type(type != null ? type : "INDIVIDUAL")
                .subscriptionPlanId(freePlan.getPlanId())
                .subscriptionPlanName(freePlan.getName())
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .build());

        tenantSettingsRepository.save(TenantSettings.builder()
                .tenantId(tenant.getTenantId())
                .timezone("UTC")
                .language("en")
                .currency("USD")
                .build());

        user.setTenantId(tenant.getTenantId());
        userRepository.save(user);

        List<UserRole> existingRoles = userRoleRepository.findByUserId(userId);
        existingRoles.stream()
                .filter(ur -> "ATTENDEE".equals(ur.getRoleName()))
                .forEach(ur -> userRoleRepository.deleteById(ur.getId()));

        Role ownerRole = roleRepository.findByName("TENANT_OWNER").orElseGet(() ->
                roleRepository.save(Role.builder()
                        .name("TENANT_OWNER")
                        .description("Tenant owner with full access")
                        .level("TENANT")
                        .tenantId(tenant.getTenantId())
                        .build()));

        userRoleRepository.save(UserRole.builder()
                .userId(user.getUserId())
                .roleId(ownerRole.getRoleId())
                .roleName(ownerRole.getName())
                .tenantId(tenant.getTenantId())
                .assignedAt(LocalDateTime.now())
                .build());

        return buildAuthResult(user);
    }

    private AuthResult buildAuthResult(User user) {
        List<String> roleNames = userRoleRepository.findByUserId(user.getUserId()).stream()
                .map(UserRole::getRoleName)
                .collect(Collectors.toList());

        Tenant tenant = user.getTenantId() != null
                ? tenantRepository.findById(user.getTenantId()).orElse(null)
                : null;

        String token = tokenPort.generateToken(user, tenant, roleNames);

        String planTier = tenant != null && tenant.getSubscriptionPlanName() != null
                ? tenant.getSubscriptionPlanName()
                : "FREE";

        return AuthResult.builder()
                .token(token)
                .userId(user.getUserId())
                .tenantId(tenant != null ? tenant.getTenantId() : null)
                .email(user.getEmail())
                .planTier(planTier)
                .build();
    }

    @Override
    @Transactional
    public AuthResult downgradeToIndividual(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        UUID tenantId = user.getTenantId();
        if (tenantId == null) {
            throw new BadRequestException("User is not an organizer/tenant member");
        }

        // 1. Delete media_asset rows — FK to tenant must be cleared before tenant delete
        mediaRepository.deleteByTenantId(tenantId);

        // 2. Remove TENANT_OWNER role — also carries tenantId, clear before tenant delete
        userRoleRepository.findByUserId(userId).stream()
                .filter(ur -> "TENANT_OWNER".equals(ur.getRoleName()))
                .forEach(userRoleRepository::delete);

        // 3. Null out user.tenantId — clears the users→tenant FK
        user.setTenantId(null);
        userRepository.save(user);

        // 4. Delete tenant_settings, then tenant — no FK dependents remain
        tenantSettingsRepository.findByTenantId(tenantId)
                .ifPresent(settings -> tenantSettingsRepository.deleteById(settings.getSettingId()));
        tenantRepository.deleteById(tenantId);

        // 5. Assign ATTENDEE role
        Role attendeeRole = roleRepository.findByName("ATTENDEE").orElseGet(() ->
                roleRepository.save(Role.builder()
                        .name("ATTENDEE")
                        .description("Normal user / Attendee")
                        .level("USER")
                        .tenantId(null)
                        .build()));

        userRoleRepository.save(UserRole.builder()
                .userId(user.getUserId())
                .roleId(attendeeRole.getRoleId())
                .roleName(attendeeRole.getName())
                .tenantId(null)
                .assignedAt(LocalDateTime.now())
                .build());

        TenantDeletedEvent deletedEvent = TenantDeletedEvent.builder().tenantId(tenantId.toString()).build();
        kafkaTemplate.send(KafkaTopics.TENANT_DELETED, tenantId.toString(), EventJsonMapper.toJson(deletedEvent));

        return buildAuthResult(user);
    }

    private String slugify(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
