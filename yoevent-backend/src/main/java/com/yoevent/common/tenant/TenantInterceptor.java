package com.yoevent.common.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Populates TenantContext from the verified JWT (subject, tenantId/scope claims,
 * authorities) attached to the request by Spring Security's resource server filter.
 * Never trusts client-supplied identity headers — those are not authenticated.
 */
public class TenantInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TenantInterceptor.class);
    private final JdbcTemplate jdbcTemplate;

    public TenantInterceptor(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            log.info("JWT Claims: {}", jwt.getClaims());

            String email = jwt.getClaimAsString("email");
            String subject = jwt.getSubject();
            String tenantId = jwt.getClaimAsString("tenantId");
            String firstName = jwt.getClaimAsString("firstName");
            if (firstName == null) firstName = jwt.getClaimAsString("given_name");
            String lastName = jwt.getClaimAsString("lastName");
            if (lastName == null) lastName = jwt.getClaimAsString("family_name");

            // Determine roles from granted authorities
            Set<String> roleSet = new HashSet<>();
            boolean isSuperAdmin = false;
            for (GrantedAuthority authority : jwtAuth.getAuthorities()) {
                String role = authority.getAuthority();
                if (role.startsWith("SCOPE_")) {
                    role = role.substring("SCOPE_".length());
                }
                roleSet.add(role);
                if ("SUPER_ADMIN".equals(role)) {
                    isSuperAdmin = true;
                }
            }

            TenantContext.setUserId(jwt.getSubject());

            // Resolve the tenant ID from the local database as the source of truth by User ID
            String resolvedTenantId = tenantId;
            if (subject != null && !subject.isBlank()) {
                try {
                    List<Map<String, Object>> users = jdbcTemplate.queryForList(
                        "SELECT tenant_id FROM users WHERE user_id = ?::uuid", subject);
                    if (!users.isEmpty()) {
                        Object dbTenantId = users.get(0).get("tenant_id");
                        resolvedTenantId = (dbTenantId != null) ? dbTenantId.toString() : null;
                    }
                } catch (Exception ignored) {}
            }

            if (resolvedTenantId != null && !resolvedTenantId.isBlank() && !"null".equals(resolvedTenantId)) {
                TenantContext.setTenantId(resolvedTenantId);
            }

            String planTier = jwt.getClaimAsString("planTier");
            if (planTier != null && !planTier.isBlank()) {
                TenantContext.setPlanTier(planTier);
            }

            TenantContext.setRoles(roleSet);
            TenantContext.setSuperAdminBypass(isSuperAdmin);
        }

        return true;
    }

    private synchronized void syncUserAndTenant(String email, String subject, String tenantId,
                                                 String firstName, String lastName, Set<String> roles) {
        try {
            List<Map<String, Object>> users = jdbcTemplate.queryForList(
                "SELECT user_id, tenant_id FROM users WHERE email = ?", email);
            if (users.isEmpty()) {
                provisionUserAndTenant(email, subject, tenantId, firstName, lastName, roles);
                return;
            }

            Map<String, Object> user = users.get(0);
            UUID oldUserId = (UUID) user.get("user_id");
            UUID oldTenantId = (UUID) user.get("tenant_id");

            UUID newUserId = UUID.fromString(subject);
            UUID newTenantId = (tenantId != null && !tenantId.isBlank() && !"null".equals(tenantId)) 
                ? UUID.fromString(tenantId) 
                : null;

            if (!newUserId.equals(oldUserId)) {
                jdbcTemplate.execute("BEGIN TRANSACTION;");

                // 1. Break cycles by setting foreign keys to NULL
                jdbcTemplate.update("UPDATE users SET tenant_id = NULL WHERE user_id = ?", oldUserId);
                if (oldTenantId != null) {
                    jdbcTemplate.update("UPDATE tenant SET owner_user_id = NULL WHERE tenant_id = ?", oldTenantId);
                }

                // 2. We can delete user_role rows to avoid FK violation, and re-create them later
                List<Map<String, Object>> existingRoles = jdbcTemplate.queryForList(
                    "SELECT role_id, role_name, assigned_at, assigned_by, event_id FROM user_role WHERE user_id = ?", oldUserId);
                jdbcTemplate.update("DELETE FROM user_role WHERE user_id = ?", oldUserId);

                // 3. Update all tables that reference user_id and tenant_id
                String[] userTables = {
                    "user_role", "exhibitor", "sponsor", "qa_question", "poll_response", "feedback", 
                    "saved_event", "registration", "orders", "waitlist_entry", "payment", "notification", "audit_log", "staff_member"
                };
                for (String table : userTables) {
                    try {
                        jdbcTemplate.update("UPDATE " + table + " SET user_id = ? WHERE user_id = ?", newUserId, oldUserId);
                    } catch (Exception ignored) {}
                }

                if (oldTenantId != null && newTenantId != null) {
                    String[] tenantTables = {
                        "platform", "role", "role_permission", "permission", "user_role", "tenant_settings", 
                        "media_asset", "users", "event", "subscription_plan", "tenant_api_key", "event_location", 
                        "event_type", "event_category", "event_settings", "event_schedule", "exhibitor", 
                        "event_analytics", "session_speaker", "session_attendee", "sponsor", "track", "session", 
                        "sponsorship_package", "qa_question", "poll", "poll_response", "feedback", "saved_event", 
                        "announcement", "networking", "certificate", "event_section", "room", "event_resource", 
                        "staff_member", "volunteer_opening", "coupon", "ticket_type", "registration", "order_items", 
                        "subscription_payment", "orders", "waitlist_entry", "payment", "refund", "tenant_withdrawal", 
                        "notification", "audit_log", "invitation", "email_campaign"
                    };
                    for (String table : tenantTables) {
                        try {
                            jdbcTemplate.update("UPDATE " + table + " SET tenant_id = ? WHERE tenant_id = ?", newTenantId, oldTenantId);
                        } catch (Exception ignored) {}
                    }
                }

                // 4. Update the primary key in users table
                jdbcTemplate.update("UPDATE users SET user_id = ? WHERE user_id = ?", newUserId, oldUserId);

                // 5. Update the primary key in tenant table
                if (oldTenantId != null && newTenantId != null) {
                    jdbcTemplate.update("UPDATE tenant SET tenant_id = ? WHERE tenant_id = ?", newTenantId, oldTenantId);
                }

                // 6. Restore the cycles
                UUID finalTenantId = (newTenantId != null) ? newTenantId : oldTenantId;
                jdbcTemplate.update("UPDATE users SET tenant_id = ? WHERE user_id = ?", finalTenantId, newUserId);
                if (finalTenantId != null) {
                    jdbcTemplate.update("UPDATE tenant SET owner_user_id = ? WHERE tenant_id = ?", newUserId, finalTenantId);
                }

                // 7. Re-insert the user_role rows
                for (Map<String, Object> r : existingRoles) {
                    jdbcTemplate.update(
                        "INSERT INTO user_role (id, tenant_id, user_id, role_id, event_id, assigned_at, assigned_by) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                        UUID.randomUUID(),
                        finalTenantId,
                        newUserId,
                        r.get("role_id"),
                        r.get("event_id"),
                        r.get("assigned_at"),
                        r.get("assigned_by")
                    );
                }

                jdbcTemplate.execute("COMMIT;");
            }
        } catch (Exception e) {
            try {
                jdbcTemplate.execute("ROLLBACK;");
            } catch (Exception ignored) {}
            e.printStackTrace();
        }
    }

    private void provisionUserAndTenant(String email, String subject, String tenantId,
                                         String jwtFirstName, String jwtLastName, Set<String> roles) {
        try {
            UUID newUserId = UUID.fromString(subject);
            UUID newTenantId = (tenantId != null && !tenantId.isBlank() && !"null".equals(tenantId)) 
                ? UUID.fromString(tenantId) 
                : null;

            // Determine if user is an attendee (no TENANT_OWNER / ADMIN / ORGANIZER role)
            boolean isAttendee = roles.isEmpty() ||
                (!roles.contains("TENANT_OWNER") && !roles.contains("ADMIN") && !roles.contains("ORGANIZER") && !roles.contains("SUPER_ADMIN"));

            jdbcTemplate.execute("BEGIN TRANSACTION;");

            // 1. Provision Tenant only if user is an organizer (not a plain attendee)
            if (newTenantId != null && !isAttendee) {
                List<Map<String, Object>> existingTenant = jdbcTemplate.queryForList(
                    "SELECT tenant_id FROM tenant WHERE tenant_id = ?", newTenantId);
                if (existingTenant.isEmpty()) {
                    String tenantName = (jwtFirstName != null ? jwtFirstName : email.split("@")[0]) + "'s Workspace";
                    String tenantSlug = email.split("@")[0] + "-" + System.currentTimeMillis();
                    
                    // Look up FREE plan ID
                    UUID planId = null;
                    try {
                        List<Map<String, Object>> plans = jdbcTemplate.queryForList(
                            "SELECT plan_id FROM subscription_plan WHERE name = 'FREE'");
                        if (!plans.isEmpty()) {
                            planId = (UUID) plans.get(0).get("plan_id");
                        }
                    } catch (Exception ignored) {}

                    jdbcTemplate.update(
                        "INSERT INTO tenant (tenant_id, plan_id, name, slug, status, created_at) VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)",
                        newTenantId, planId, tenantName, tenantSlug, "ACTIVE"
                    );

                    // Provision Tenant Settings
                    UUID settingId = UUID.randomUUID();
                    jdbcTemplate.update(
                        "INSERT INTO tenant_settings (setting_id, tenant_id, theme, timezone, language, currency) VALUES (?, ?, ?, ?, ?, ?)",
                        settingId, newTenantId, "LIGHT", "UTC", "en", "USD"
                    );
                }
            }

            // 2. Provision User with real name from JWT if available
            String resolvedFirstName = (jwtFirstName != null && !jwtFirstName.isBlank()) ? jwtFirstName : email.split("@")[0];
            String resolvedLastName = (jwtLastName != null && !jwtLastName.isBlank()) ? jwtLastName : "";
            // For attendees, don't link a tenantId
            UUID userTenantId = isAttendee ? null : newTenantId;

            jdbcTemplate.update(
                "INSERT INTO users (user_id, tenant_id, first_name, last_name, email, password_hash, status, email_verified, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)",
                newUserId, userTenantId, resolvedFirstName, resolvedLastName, email,
                "$2a$10$placeholderhashplaceholderhashplaceholderhash", "ACTIVE", true
            );

            // 3. Assign correct role
            String roleName = isAttendee ? "ATTENDEE" : "TENANT_OWNER";
            List<Map<String, Object>> roleList = jdbcTemplate.queryForList(
                "SELECT role_id FROM role WHERE name = ?", roleName);
            UUID roleId;
            if (!roleList.isEmpty()) {
                roleId = (UUID) roleList.get(0).get("role_id");
            } else {
                roleId = UUID.randomUUID();
                jdbcTemplate.update(
                    "INSERT INTO role (role_id, name, description) VALUES (?, ?, ?)",
                    roleId, roleName, isAttendee ? "Attendee / Normal user" : "Tenant Owner Role"
                );
            }

            jdbcTemplate.update(
                "INSERT INTO user_role (id, tenant_id, user_id, role_id, assigned_at) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)",
                UUID.randomUUID(), userTenantId, newUserId, roleId
            );

            // 4. Only update tenant owner for organizers
            if (!isAttendee && newTenantId != null) {
                jdbcTemplate.update("UPDATE tenant SET owner_user_id = ? WHERE tenant_id = ?", newUserId, newTenantId);
            }

            jdbcTemplate.execute("COMMIT;");
            log.info("Successfully provisioned JIT User: {} (role={}) and Tenant: {}", newUserId, roleName, userTenantId);
        } catch (Exception e) {
            try {
                jdbcTemplate.execute("ROLLBACK;");
            } catch (Exception ignored) {}
            log.error("Failed to provision JIT User and Tenant", e);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        TenantContext.clear();
    }
}
