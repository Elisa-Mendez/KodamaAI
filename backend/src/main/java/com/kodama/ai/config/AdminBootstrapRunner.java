package com.kodama.ai.config;

import com.kodama.ai.entity.Role;
import com.kodama.ai.entity.User;
import com.kodama.ai.repository.RoleRepository;
import com.kodama.ai.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final BootstrapProperties bootstrapProperties;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrapRunner(BootstrapProperties bootstrapProperties,
                                RoleRepository roleRepository,
                                UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
        this.bootstrapProperties = bootstrapProperties;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!bootstrapProperties.isEnabled()) {
            return;
        }
        createUserIfMissing(
                bootstrapProperties.getAdminUsername(),
                bootstrapProperties.getAdminEmail(),
                bootstrapProperties.getAdminPassword(),
                "Administrador KODAMA",
                "ROLE_ADMIN"
        );
        createUserIfMissing(
                bootstrapProperties.getStaffUsername(),
                bootstrapProperties.getStaffEmail(),
                bootstrapProperties.getStaffPassword(),
                "Personal de Atención KODAMA",
                "ROLE_STAFF"
        );
    }

    private void createUserIfMissing(String username, String email, String rawPassword, String fullName, String roleName) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            return;
        }
        if (userRepository.existsByUsername(username)) {
            return;
        }
        Role role = roleRepository.findByName(roleName).orElse(null);
        if (role == null) {
            log.warn("Role {} not found; skipping bootstrap for user {}", roleName, username);
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        userRepository.save(user);
        log.info("Initialized default {} account '{}'", roleName, username);
    }
}
