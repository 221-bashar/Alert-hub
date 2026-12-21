package com.mst.alerthub.user.seed;

import com.mst.alerthub.common.model.Permission;
import com.mst.alerthub.user.entity.Role;
import com.mst.alerthub.user.entity.User;
import com.mst.alerthub.user.entity.UserRole;
import com.mst.alerthub.user.repository.RoleRepository;
import com.mst.alerthub.user.repository.UserRepository;
import com.mst.alerthub.user.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final String adminPassword;
    private final String yonesPassword;

    public DataSeeder(
        RoleRepository roleRepository,
        UserRepository userRepository,
        UserRoleRepository userRoleRepository,
        PasswordEncoder passwordEncoder,
        JdbcTemplate jdbcTemplate,
        @Value("${seed.admin-password}") String adminPassword,
        @Value("${seed.yones-password}") String yonesPassword) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.adminPassword = adminPassword;
        this.yonesPassword = yonesPassword;
    }

    @Override
    public void run(String... args) {
        seedRoles();
        seedUsers();
        seedUserRoles();
    }

    private void seedRoles() {
        for (Permission permission : Permission.values()) {
            if (!roleRepository.existsByRole(permission)) {
                Role entity = new Role();
                entity.setRole(permission);
                roleRepository.save(entity);
            }
        }
    }

    private void seedUsers() {
        seedUser("admin", "admin@gmail.com", "0505533355", adminPassword, true);

        if (!userRepository.existsByUsername("Yones")) {
            jdbcTemplate.execute("ALTER TABLE users AUTO_INCREMENT = 1001");
        }
        seedUser("Yones", "deraweyones@gmail.com", "0549155448", yonesPassword, false);
    }

    private void seedUser(String username, String email, String phone, String rawPassword, boolean isAdmin) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPhone(phone);
            user.setPasswordHash(passwordEncoder.encode(rawPassword));
            user.setAdmin(isAdmin);
            userRepository.save(user);
        }
    }

    private void seedUserRoles() {
        User yones = userRepository.findByUsername("Yones")
            .orElseThrow(() -> new IllegalStateException("Yones user must exist before seeding user_role"));

        List<Permission> yonesPermissions = List.of(
            Permission.createAction,
            Permission.updateAction,
            Permission.deleteAction,
            Permission.triggerScan,
            Permission.read
        );

        for (Permission permission : yonesPermissions) {
            Role role = roleRepository.findByRole(permission)
                .orElseThrow(() -> new IllegalStateException("Role not found: " + permission));

            if (!userRoleRepository.existsByUserAndRole(yones, role)) {
                UserRole userRole = new UserRole();
                userRole.setUser(yones);
                userRole.setRole(role);
                userRoleRepository.save(userRole);
            }
        }
    }
}
