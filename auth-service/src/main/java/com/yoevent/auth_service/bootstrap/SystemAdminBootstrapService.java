package com.yoevent.auth_service.bootstrap;

import com.yoevent.auth_service.entity.Role;
import com.yoevent.auth_service.entity.SubscriptionPlan;
import com.yoevent.auth_service.entity.User;
import com.yoevent.auth_service.entity.UserRole;
import com.yoevent.auth_service.repository.RoleRepository;
import com.yoevent.auth_service.repository.SubscriptionPlanRepository;
import com.yoevent.auth_service.repository.UserRepository;
import com.yoevent.auth_service.repository.UserRoleRepository;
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

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String SUPER_ADMIN_EMAIL = "admin@yoevent.com";
    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Bootstrapping system defaults...");

        bootstrapSubscriptionPlans();
        bootstrapAdminUser();
    }

    private void bootstrapSubscriptionPlans() {
        if (subscriptionPlanRepository.findByName("FREE").isEmpty()) {
            subscriptionPlanRepository.save(SubscriptionPlan.builder()
                    .name("FREE")
                    .price(BigDecimal.ZERO)
                    .billingCycle("NONE")
                    .maxEvents(3)
                    .maxUsers(1)
                    .maxAttendeesPerEvent(50)
                    .featuresEnabled("BASIC_EVENT")
                    .createdAt(LocalDateTime.now())
                    .build());
            log.info("Created FREE subscription plan.");
        }

        if (subscriptionPlanRepository.findByName("BASIC").isEmpty()) {
            subscriptionPlanRepository.save(SubscriptionPlan.builder()
                    .name("BASIC")
                    .price(new BigDecimal("29.99"))
                    .billingCycle("MONTHLY")
                    .maxEvents(20)
                    .maxUsers(5)
                    .maxAttendeesPerEvent(500)
                    .featuresEnabled("BASIC_EVENT,TICKET_SALES,ANALYTICS")
                    .createdAt(LocalDateTime.now())
                    .build());
            log.info("Created BASIC subscription plan.");
        }

        if (subscriptionPlanRepository.findByName("PREMIUM").isEmpty()) {
            subscriptionPlanRepository.save(SubscriptionPlan.builder()
                    .name("PREMIUM")
                    .price(new BigDecimal("99.99"))
                    .billingCycle("MONTHLY")
                    .maxEvents(-1)
                    .maxUsers(-1)
                    .maxAttendeesPerEvent(-1)
                    .featuresEnabled("BASIC_EVENT,TICKET_SALES,ANALYTICS,CUSTOM_DOMAIN,EMAIL_CAMPAIGNS,NETWORKING")
                    .createdAt(LocalDateTime.now())
                    .build());
            log.info("Created PREMIUM subscription plan.");
        }
    }

    private void bootstrapAdminUser() {
        Role superAdminRole = roleRepository.findByName(SUPER_ADMIN_ROLE).orElseGet(() -> {
            Role role = Role.builder()
                    .name(SUPER_ADMIN_ROLE)
                    .description("Platform Level System Administrator")
                    .level("SYSTEM")
                    .build();
            role = roleRepository.save(role);
            log.info("Created SUPER_ADMIN role.");
            return role;
        });

        if (userRepository.findByEmail(SUPER_ADMIN_EMAIL).isEmpty()) {
            User adminUser = User.builder()
                    .firstName("System")
                    .lastName("Administrator")
                    .email(SUPER_ADMIN_EMAIL)
                    .passwordHash(passwordEncoder.encode("Admin@YoEvent2025!"))
                    .status("ACTIVE")
                    .emailVerified(true)
                    .createdAt(LocalDateTime.now())
                    .build();
            adminUser = userRepository.save(adminUser);

            userRoleRepository.save(UserRole.builder()
                    .user(adminUser)
                    .role(superAdminRole)
                    .assignedAt(LocalDateTime.now())
                    .build());

            log.info("Created default SUPER_ADMIN user: {}", SUPER_ADMIN_EMAIL);
        } else {
            log.info("SUPER_ADMIN user already exists.");
        }
    }
}
