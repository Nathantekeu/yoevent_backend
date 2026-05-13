package com.yoevent.auth_service.bootstrap;

import com.yoevent.auth_service.entity.Role;
import com.yoevent.auth_service.entity.User;
import com.yoevent.auth_service.entity.UserRole;
import com.yoevent.auth_service.repository.RoleRepository;
import com.yoevent.auth_service.repository.UserRepository;
import com.yoevent.auth_service.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SystemAdminBootstrapService implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    private static final String SUPER_ADMIN_EMAIL = "admin@yoevent.com";
    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Checking for SUPER_ADMIN system user...");

        // 1. Ensure SUPER_ADMIN role exists
        Optional<Role> roleOpt = roleRepository.findAll().stream()
                .filter(r -> SUPER_ADMIN_ROLE.equals(r.getName()))
                .findFirst();

        Role superAdminRole;
        if (roleOpt.isEmpty()) {
            superAdminRole = Role.builder()
                    .name(SUPER_ADMIN_ROLE)
                    .description("Platform Level System Administrator")
                    .level("SYSTEM")
                    .build();
            superAdminRole = roleRepository.save(superAdminRole);
            log.info("Created SUPER_ADMIN role.");
        } else {
            superAdminRole = roleOpt.get();
        }

        // 2. Ensure SUPER_ADMIN user exists (tenantId = null implies platform level)
        Optional<User> userOpt = userRepository.findAll().stream()
                .filter(u -> SUPER_ADMIN_EMAIL.equals(u.getEmail()))
                .findFirst();

        if (userOpt.isEmpty()) {
            User adminUser = User.builder()
                    .firstName("System")
                    .lastName("Administrator")
                    .email(SUPER_ADMIN_EMAIL)
                    // In a real app, this should be a bcrypt hashed password
                    .passwordHash("CHANGE_ME_IN_PRODUCTION")
                    .status("ACTIVE")
                    .emailVerified(true)
                    .createdAt(LocalDateTime.now())
                    .build();
            // Note: tenantId is null natively when using Builder without specifying it
            
            adminUser = userRepository.save(adminUser);

            // Assign role
            UserRole userRole = UserRole.builder()
                    .user(adminUser)
                    .role(superAdminRole)
                    .assignedAt(LocalDateTime.now())
                    .build();
            userRoleRepository.save(userRole);

            log.info("Created default SUPER_ADMIN user: {}", SUPER_ADMIN_EMAIL);
        } else {
            log.info("SUPER_ADMIN user already exists.");
        }
    }
}
