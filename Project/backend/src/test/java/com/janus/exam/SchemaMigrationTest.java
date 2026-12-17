package com.janus.exam;

import com.janus.exam.config.JwtProperties;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SchemaMigrationTest {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JwtProperties jwtProperties;

    @Test
    void contextLoadsAndAllSchemaTablesAndRolesAreValidated() {
        assertThat(roleRepository.findByName(RoleName.ADMIN)).isPresent();
        assertThat(roleRepository.findByName(RoleName.FACULTY)).isPresent();
        assertThat(roleRepository.findByName(RoleName.STUDENT)).isPresent();
        assertThat(jwtProperties.secret()).isNotBlank();
        assertThat(jwtProperties.expirationMs()).isPositive();
    }
}
