package com.janus.day38;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKey;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.filter.OncePerRequestFilter;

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
    @Bean AuthenticationManager authenticationManager(UserDetailsService users,PasswordEncoder encoder){
        DaoAuthenticationProvider provider=new DaoAuthenticationProvider();
        provider.setUserDetailsService(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }
    @Bean JwtFilter jwtFilter(JwtService jwt){return new JwtFilter(jwt);}
    @Bean SecurityFilterChain security(org.springframework.security.config.annotation.web.builders.HttpSecurity http,JwtFilter filter)throws Exception{
        return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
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
    String validate(String token,String type){
        Claims claims=Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        if(!type.equals(claims.get("type",String.class)))throw new JwtException("Wrong token type");
        return claims.getSubject();
    }
    boolean active(String token){return refreshTokens.containsKey(token);}
    void revoke(String token){refreshTokens.remove(token);}
}
class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    JwtFilter(JwtService jwt){this.jwt=jwt;}
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
        String header=request.getHeader("Authorization");
        if(header!=null&&header.startsWith("Bearer ")){
            try{
                String username=jwt.validate(header.substring(7),"access");
                var auth=new UsernamePasswordAuthenticationToken(username,null,List.of(new SimpleGrantedAuthority("ROLE_USER")));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }catch(JwtException ex){response.sendError(401,"Invalid or expired token");return;}
        }
        chain.doFilter(request,response);
    }
}
@RestController
class AuthController {
    private final AuthenticationManager manager;private final JwtService jwt;
    AuthController(AuthenticationManager manager,JwtService jwt){this.manager=manager;this.jwt=jwt;}
    @PostMapping("/auth/login") TokenResponse login(@RequestBody LoginRequest request){
        manager.authenticate(new UsernamePasswordAuthenticationToken(request.username(),request.password()));
        return new TokenResponse(jwt.access(request.username()),jwt.refresh(request.username()));
    }
    @PostMapping("/auth/refresh") TokenResponse refresh(@RequestBody Map<String,String> body){
        String token=body.get("refreshToken");
        if(token==null||!jwt.active(token))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        String username;
        try { username=jwt.validate(token,"refresh"); }
        catch(JwtException ex) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid or expired refresh token"); }
        jwt.revoke(token);
        return new TokenResponse(jwt.access(username),jwt.refresh(username));
    }
    @PostMapping("/auth/logout") ResponseEntity<Void> logout(@RequestBody Map<String,String> body){
        String token=body.get("refreshToken");
        if(token!=null)jwt.revoke(token);
        return ResponseEntity.noContent().build();
    }
}
@RestController
class DemoController {
    @GetMapping("/api/secure") String secure(){return "Authenticated request successful";}
}