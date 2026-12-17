package com.janus.exam.auth.service;

import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.RoleRepository;
import java.time.Instant;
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
    private final boolean resetExistingAdmin;

    public BootstrapAdminInitializer(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_BOOTSTRAP_EMAIL:}") String bootstrapEmail,
            @Value("${ADMIN_BOOTSTRAP_PASSWORD:}") String bootstrapPassword,
            @Value("${ADMIN_BOOTSTRAP_NAME:Platform Administrator}") String bootstrapName,
            @Value("${ADMIN_BOOTSTRAP_RESET:false}") boolean resetExistingAdmin
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapEmail = bootstrapEmail;
        this.bootstrapPassword = bootstrapPassword;
        this.bootstrapName = bootstrapName;
        this.resetExistingAdmin = resetExistingAdmin;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (bootstrapEmail.isBlank() || bootstrapPassword.isBlank()) {
            return;
        }
        String normalizedEmail = bootstrapEmail.trim().toLowerCase();
        if (bootstrapPassword.length() < 8) {
            log.warn("Skipping ADMIN bootstrap/reset because ADMIN_BOOTSTRAP_PASSWORD is shorter than 8 characters");
            return;
        }

        if (userRepository.countByRoleName(RoleName.ADMIN) > 0) {
            if (!resetExistingAdmin) {
                return;
            }
            userRepository.findByEmailWithRole(normalizedEmail).ifPresent(existing -> {
                if (existing.getRole().getName() == RoleName.ADMIN) {
                    existing.setPasswordHash(passwordEncoder.encode(bootstrapPassword));
                    existing.setEnabled(true);
                    existing.setEmailVerified(true);
                    if (existing.getEmailVerifiedAt() == null) {
                        existing.setEmailVerifiedAt(Instant.now());
                    }
                    existing.incrementTokenVersion();
                    userRepository.save(existing);
                    log.info("Reset bootstrap ADMIN credentials for: {}", existing.getEmail());
                }
            });
            return;
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("ADMIN role missing in database"));

        AppUser admin = new AppUser();
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(bootstrapPassword));
        admin.setFullName(bootstrapName.trim());
        admin.setRole(adminRole);
        admin.setEnabled(true);
        admin.setEmailVerified(true);
        admin.setEmailVerifiedAt(Instant.now());
        userRepository.save(admin);

        log.info("Initialized bootstrap ADMIN user: {}", admin.getEmail());
    }
}
