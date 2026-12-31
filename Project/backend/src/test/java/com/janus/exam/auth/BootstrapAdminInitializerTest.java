package com.janus.exam.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.janus.exam.auth.service.BootstrapAdminInitializer;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.RoleRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class BootstrapAdminInitializerTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void createsInitialAdminOnlyWhenMissingAndSupportsControlledResetWhenFlagged() throws Exception {
        AppUserRepository userRepository = mock(AppUserRepository.class);
        RoleRepository roleRepository = mock(RoleRepository.class);

        Role adminRole = new Role();
        adminRole.setName(RoleName.ADMIN);

        // 1. Creates first admin when count == 0
        when(userRepository.countByRoleName(RoleName.ADMIN)).thenReturn(0L);
        when(userRepository.existsByEmailIgnoreCase("admin@school.edu")).thenReturn(false);
        when(roleRepository.findByName(RoleName.ADMIN)).thenReturn(Optional.of(adminRole));

        BootstrapAdminInitializer createRunner = new BootstrapAdminInitializer(
                userRepository, roleRepository, passwordEncoder,
                "admin@school.edu", "InitialPass!2026", "Chief Admin", false
        );
        createRunner.run(null);
        verify(userRepository).save(any(AppUser.class));

        // 2. Skips reset when ADMIN already exists and resetExistingAdmin = false
        AppUserRepository skipRepo = mock(AppUserRepository.class);
        when(skipRepo.countByRoleName(RoleName.ADMIN)).thenReturn(1L);
        BootstrapAdminInitializer skipRunner = new BootstrapAdminInitializer(
                skipRepo, roleRepository, passwordEncoder,
                "admin@school.edu", "AnotherPass!2026", "Chief Admin", false
        );
        skipRunner.run(null);
        verify(skipRepo, never()).save(any(AppUser.class));

        // 3. Resets existing admin password and increments tokenVersion when resetExistingAdmin = true
        AppUser existingAdmin = new AppUser();
        existingAdmin.setEmail("admin@school.edu");
        existingAdmin.setRole(adminRole);
        existingAdmin.setEnabled(false);
        existingAdmin.setPasswordHash(passwordEncoder.encode("OldPass!2026"));

        AppUserRepository resetRepo = mock(AppUserRepository.class);
        when(resetRepo.countByRoleName(RoleName.ADMIN)).thenReturn(1L);
        when(resetRepo.findByEmailWithRole("admin@school.edu")).thenReturn(Optional.of(existingAdmin));

        BootstrapAdminInitializer resetRunner = new BootstrapAdminInitializer(
                resetRepo, roleRepository, passwordEncoder,
                "admin@school.edu", "RecoveredPass!2026", "Chief Admin", true
        );
        resetRunner.run(null);

        assertThat(existingAdmin.isEnabled()).isTrue();
        assertThat(existingAdmin.isEmailVerified()).isTrue();
        assertThat(existingAdmin.getTokenVersion()).isEqualTo(1);
        assertThat(passwordEncoder.matches("RecoveredPass!2026", existingAdmin.getPasswordHash())).isTrue();
        verify(resetRepo).save(existingAdmin);
    }
}
