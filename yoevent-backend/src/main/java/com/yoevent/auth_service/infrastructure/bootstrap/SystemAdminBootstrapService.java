package com.yoevent.auth_service.infrastructure.bootstrap;

import com.yoevent.auth_service.domain.model.Role;
import com.yoevent.auth_service.domain.model.SubscriptionPlan;
import com.yoevent.auth_service.domain.model.User;
import com.yoevent.auth_service.domain.model.UserRole;
import com.yoevent.auth_service.domain.port.out.RoleRepositoryPort;
import com.yoevent.auth_service.domain.port.out.SubscriptionPlanRepositoryPort;
import com.yoevent.auth_service.domain.port.out.UserRepositoryPort;
import com.yoevent.auth_service.domain.port.out.UserRoleRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Component
@RequiredArgsConstructor
@Slf4j
public class SystemAdminBootstrapService implements CommandLineRunner {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final UserRoleRepositoryPort userRoleRepository;
    private final SubscriptionPlanRepositoryPort subscriptionPlanRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String SUPER_ADMIN_EMAIL = "admin@yoevent.com";
    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Bootstrapping system defaults...");
        bootstrapSubscriptionPlans();
        bootstrapAdminUser();
    }

    private void bootstrapSubscriptionPlans() {
        if (subscriptionPlanRepository.findByName("FREE").isEmpty()) {
            subscriptionPlanRepository.save(SubscriptionPlan.builder()
                    .name("FREE").price(BigDecimal.ZERO).billingCycle("NONE")
                    .maxEvents(3).maxUsers(1).maxAttendeesPerEvent(50)
                    .featuresEnabled("BASIC_EVENT").createdAt(LocalDateTime.now()).build());
            log.info("Created FREE subscription plan.");
        }
        if (subscriptionPlanRepository.findByName("BASIC").isEmpty()) {
            subscriptionPlanRepository.save(SubscriptionPlan.builder()
                    .name("BASIC").price(new BigDecimal("29.99")).billingCycle("MONTHLY")
                    .maxEvents(20).maxUsers(5).maxAttendeesPerEvent(500)
                    .featuresEnabled("BASIC_EVENT,TICKET_SALES,ANALYTICS").createdAt(LocalDateTime.now()).build());
            log.info("Created BASIC subscription plan.");
        }
        if (subscriptionPlanRepository.findByName("PREMIUM").isEmpty()) {
            subscriptionPlanRepository.save(SubscriptionPlan.builder()
                    .name("PREMIUM").price(new BigDecimal("99.99")).billingCycle("MONTHLY")
                    .maxEvents(-1).maxUsers(-1).maxAttendeesPerEvent(-1)
                    .featuresEnabled("BASIC_EVENT,TICKET_SALES,ANALYTICS,CUSTOM_DOMAIN,EMAIL_CAMPAIGNS,NETWORKING")
                    .createdAt(LocalDateTime.now()).build());
            log.info("Created PREMIUM subscription plan.");
        }
        if (subscriptionPlanRepository.findByName("MEGA").isEmpty()) {
            subscriptionPlanRepository.save(SubscriptionPlan.builder()
                    .name("MEGA").price(new BigDecimal("299.99")).billingCycle("MONTHLY")
                    .maxEvents(-1).maxUsers(-1).maxAttendeesPerEvent(-1)
                    .featuresEnabled("BASIC_EVENT,TICKET_SALES,ANALYTICS,CUSTOM_DOMAIN,EMAIL_CAMPAIGNS,NETWORKING,WHITE_LABEL,DEDICATED_SUPPORT,SLA,API_PRIORITY")
                    .createdAt(LocalDateTime.now()).build());
            log.info("Created MEGA subscription plan.");
        }
    }

    private void bootstrapAdminUser() {
        Role superAdminRole = roleRepository.findByName(SUPER_ADMIN_ROLE).orElseGet(() -> {
            Role role = roleRepository.save(Role.builder()
                    .name(SUPER_ADMIN_ROLE)
                    .description("Platform Level System Administrator")
                    .level("SYSTEM")
                    .build());
            log.info("Created SUPER_ADMIN role.");
            return role;
        });

        if (userRepository.findByEmail(SUPER_ADMIN_EMAIL).isEmpty()) {
            User adminUser = userRepository.save(User.builder()
                    .firstName("System")
                    .lastName("Administrator")
                    .email(SUPER_ADMIN_EMAIL)
                    .passwordHash(passwordEncoder.encode("Admin@YoEvent2025!"))
                    .status("ACTIVE")
                    .emailVerified(true)
                    .createdAt(LocalDateTime.now())
                    .build());

            userRoleRepository.save(UserRole.builder()
                    .userId(adminUser.getUserId())
                    .roleId(superAdminRole.getRoleId())
                    .roleName(superAdminRole.getName())
                    .assignedAt(LocalDateTime.now())
                    .build());

            log.info("Created default SUPER_ADMIN user: {}", SUPER_ADMIN_EMAIL);
        } else {
            log.info("SUPER_ADMIN user already exists.");
        }
    }
}
