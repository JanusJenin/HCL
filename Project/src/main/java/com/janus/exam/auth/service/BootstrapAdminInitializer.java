package com.janus.exam.auth.service;

import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Optionally creates an initial ADMIN account on startup when no ADMIN exists
 * and ADMIN_BOOTSTRAP_EMAIL / ADMIN_BOOTSTRAP_PASSWORD environment variables are provided.
 */
@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String bootstrapEmail;
    private final String bootstrapPassword;
    private final String bootstrapName;

    public BootstrapAdminInitializer(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_BOOTSTRAP_EMAIL:}") String bootstrapEmail,
            @Value("${ADMIN_BOOTSTRAP_PASSWORD:}") String bootstrapPassword,
            @Value("${ADMIN_BOOTSTRAP_NAME:Platform Administrator}") String bootstrapName
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapEmail = bootstrapEmail;
        this.bootstrapPassword = bootstrapPassword;
        this.bootstrapName = bootstrapName;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (bootstrapEmail.isBlank() || bootstrapPassword.isBlank()) {
            return;
        }
        if (userRepository.countByRoleName(RoleName.ADMIN) > 0) {
            return;
        }
        if (userRepository.existsByEmailIgnoreCase(bootstrapEmail.trim())) {
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("ADMIN role missing in database"));

        AppUser admin = new AppUser();
        admin.setEmail(bootstrapEmail.trim().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(bootstrapPassword));
        admin.setFullName(bootstrapName.trim());
        admin.setRole(adminRole);
        admin.setEnabled(true);
        userRepository.save(admin);

        log.info("Initialized bootstrap ADMIN user: {}", admin.getEmail());
    }
}
