package com.janus.day37;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import javax.sql.DataSource;

@SpringBootApplication
public class BookSecurityApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookSecurityApplication.class, args);
    }

    @Bean
    UserDetailsManager userDetailsManager(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    @Bean
    ApplicationRunner seedUsers(UserDetailsManager users, PasswordEncoder encoder) {
        return args -> {
            if (!users.userExists("reader")) {
                users.createUser(User.withUsername("reader")
                        .password(encoder.encode("reader123"))
                        .roles("USER").build());
            }
            if (!users.userExists("admin")) {
                users.createUser(User.withUsername("admin")
                        .password(encoder.encode("admin123"))
                        .roles("USER", "ADMIN").build());
            }
        };
    }
}