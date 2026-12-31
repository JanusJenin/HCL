package com.janus.day37;

import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class BookSecurityApplication {
    public static void main(String[] args){SpringApplication.run(BookSecurityApplication.class,args);}
    @Bean UserDetailsService users(PasswordEncoder encoder){
        UserDetails user=User.withUsername("reader").password(encoder.encode("reader123")).roles("USER").build();
        UserDetails admin=User.withUsername("admin").password(encoder.encode("admin123")).roles("USER","ADMIN").build();
        return new InMemoryUserDetailsManager(user,admin);
    }
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
        return http.csrf(csrf->csrf.disable())
          .authorizeHttpRequests(auth->auth
            .requestMatchers(HttpMethod.GET,"/api/v1/books/**").hasAnyRole("USER","ADMIN")
            .requestMatchers("/api/v1/books/**").hasRole("ADMIN")
            .anyRequest().authenticated())
          .httpBasic(Customizer.withDefaults()).build();
    }
}
@RestController @RequestMapping("/api/v1/books")
class BookController {
    @GetMapping List<String> all(){return List.of("Java Basics","Spring Boot");}
    @PostMapping @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    String create(){return "Book created by admin";}
}