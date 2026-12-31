package com.janus.day38;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKey;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class JwtAuthenticationApplication {
    public static void main(String[] args){SpringApplication.run(JwtAuthenticationApplication.class,args);}
    @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService users(PasswordEncoder encoder){
        return new InMemoryUserDetailsManager(User.withUsername("user").password(encoder.encode("user123")).roles("USER").build());
    }
    @Bean SecretKey signingKey(@Value("${APP_JWT_SECRET:change-this-demo-secret-key-to-at-least-32-bytes}") String secret){
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    @Bean JwtService jwtService(SecretKey key){return new JwtService(key);}
    @Bean SecurityFilterChain security(HttpSecurity http, JwtFilter filter)throws Exception{
        return http.csrf(csrf->csrf.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
          .authorizeHttpRequests(a->a.requestMatchers("/auth/login","/auth/refresh","/auth/logout").permitAll().anyRequest().authenticated())
          .addFilterBefore(filter,UsernamePasswordAuthenticationFilter.class).build();
    }
}
record LoginRequest(String username,String password){}
record TokenResponse(String accessToken,String refreshToken){}
class JwtService {
    private final SecretKey key;
    private final Map<String,String> refreshTokens=new ConcurrentHashMap<>();
    JwtService(SecretKey key){this.key=key;}
    String access(String username){return Jwts.builder().subject(username).claim("type","access").issuedAt(new Date()).expiration(Date.from(Instant.now().plusSeconds(300))).signWith(key).compact();}
    String refresh(String username){String token=Jwts.builder().subject(username).claim("type","refresh").issuedAt(new Date()).expiration(Date.from(Instant.now().plusSeconds(86400))).signWith(key).compact();refreshTokens.put(token,username);return token;}
    String validate(String token,String expectedType){
        Claims c=Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        if(!expectedType.equals(c.get("type",String.class)))throw new JwtException("Wrong token type");
        return c.getSubject();
    }
    boolean isRefreshActive(String token){return refreshTokens.containsKey(token);}
    void revoke(String token){refreshTokens.remove(token);}
}
class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    JwtFilter(JwtService jwt){this.jwt=jwt;}
    protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest req,jakarta.servlet.http.HttpServletResponse res,jakarta.servlet.FilterChain chain)throws java.io.IOException,jakarta.servlet.ServletException{
        String header=req.getHeader("Authorization");
        if(header!=null&&header.startsWith("Bearer ")){
            try{
                String username=jwt.validate(header.substring(7),"access");
                var auth=new UsernamePasswordAuthenticationToken(username,null,List.of(new SimpleGrantedAuthority("ROLE_USER")));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }catch(JwtException ex){res.sendError(401,"Invalid or expired token");return;}
        }
        chain.doFilter(req,res);
    }
}
@RestController
class AuthController {
    private final AuthenticationManager manager; private final JwtService jwt;
    AuthController(UserDetailsService users,PasswordEncoder encoder,JwtService jwt){
        this.manager=new ProviderManager(new DaoAuthenticationProvider(){{
            setUserDetailsService(users);setPasswordEncoder(encoder);
        }});this.jwt=jwt;
    }
    @PostMapping("/auth/login") TokenResponse login(@RequestBody LoginRequest request){
        manager.authenticate(new UsernamePasswordAuthenticationToken(request.username(),request.password()));
        return new TokenResponse(jwt.access(request.username()),jwt.refresh(request.username()));
    }
    @PostMapping("/auth/refresh") TokenResponse refresh(@RequestBody Map<String,String> body){
        String token=body.get("refreshToken");
        if(token==null||!jwt.isRefreshActive(token))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        String username=jwt.validate(token,"refresh");
        jwt.revoke(token);
        return new TokenResponse(jwt.access(username),jwt.refresh(username));
    }
    @PostMapping("/auth/logout") ResponseEntity<Void> logout(@RequestBody Map<String,String> body){
        jwt.revoke(body.get("refreshToken"));return ResponseEntity.noContent().build();
    }
}
@RestController
class DemoController {
    @GetMapping("/api/secure") String secure(){return "Authenticated request successful";}
}