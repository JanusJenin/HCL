package com.janus.assignment7;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class SecurityJwtApplication {
    public static void main(String[] args) { SpringApplication.run(SecurityJwtApplication.class, args); }

    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService users(PasswordEncoder encoder) {
        return username -> {
            if ("admin".equals(username)) return User.withUsername("admin").password(encoder.encode("admin123")).roles("ADMIN").build();
            if ("student".equals(username)) return User.withUsername("student").password(encoder.encode("student123")).roles("STUDENT").build();
            throw new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found");
        };
    }

    @Bean SecretKey jwtKey(@Value("${app.jwt.secret}") String secret) {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }
    @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception { return config.getAuthenticationManager(); }
    @Bean JwtFilter jwtFilter(SecretKey key) { return new JwtFilter(key); }

    @Bean SecurityFilterChain security(HttpSecurity http, JwtFilter filter) throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**", "/api/auth/login").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/student/**").hasAnyRole("ADMIN", "STUDENT")
                .anyRequest().authenticated())
            .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((req,res,ex) -> res.sendError(HttpStatus.UNAUTHORIZED.value()))
                .accessDeniedHandler((req,res,ex) -> res.sendError(HttpStatus.FORBIDDEN.value())))
            .build();
    }
}

@RestController
@RequestMapping("/api")
class DemoController {
    private final AuthenticationManager manager;
    private final SecretKey key;
    @Value("${app.jwt.expiration-ms}") private long expiry;
    DemoController(AuthenticationManager manager, SecretKey key) { this.manager = manager; this.key = key; }

    @GetMapping("/public/info") Map<String,String> publicInfo() { return Map.of("message", "Public endpoint"); }
    @GetMapping("/student/profile") Map<String,String> profile() { return Map.of("message", "Protected student profile"); }
    @GetMapping("/admin/dashboard") Map<String,String> dashboard() { return Map.of("message", "Admin dashboard"); }

    @PostMapping("/auth/login")
    Map<String,String> login(@RequestBody LoginRequest request) {
        var auth = manager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        String role = auth.getAuthorities().iterator().next().getAuthority();
        String token = Jwts.builder().subject(auth.getName()).claim("role", role)
            .issuedAt(new java.util.Date()).expiration(new java.util.Date(System.currentTimeMillis() + expiry))
            .signWith(key).compact();
        return Map.of("accessToken", token, "tokenType", "Bearer", "expiresInSeconds", String.valueOf(expiry / 1000));
    }
}
record LoginRequest(String username, String password) {}

class JwtFilter extends OncePerRequestFilter {
    private final SecretKey key;
    JwtFilter(SecretKey key) { this.key = key; }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            try {
                var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(header.substring(7)).getPayload();
                String role = claims.get("role", String.class);
                var auth = new UsernamePasswordAuthenticationToken(claims.getSubject(), null,
                    List.of(new SimpleGrantedAuthority(role)));
                org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (io.jsonwebtoken.JwtException | IllegalArgumentException ex) {
                org.springframework.security.core.context.SecurityContextHolder.clearContext();
                response.sendError(HttpStatus.UNAUTHORIZED.value());
                return;
            }
        }
        chain.doFilter(request, response);
    }
}