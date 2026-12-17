# Module 6 — Spring Security and JWT

## Learning Outcome

Understand authentication, authorization, and JWT-based API protection.

## 1. Core Notes

- **Authentication:** Checks who the user is.
- **Authorization:** Checks what the user is allowed to access.
- Spring Security uses a filter chain to check requests before they reach controllers.
- A JWT has three parts: header, payload, and signature.
- JWT payload is encoded, not encrypted by default.
- A client sends a token with protected requests using `Authorization: Bearer <token>`.
- Stateless APIs validate each request without using a server-side session.
- Use password hashing, HTTPS, token expiry, and role-based access.
- Never store passwords or secrets in a token or log real bearer tokens.

## 2. Simple Security Configuration

Add Spring Security and OAuth2 Resource Server dependencies to a Spring Boot project.

**SecurityConfig.java**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/health").permitAll()
                .requestMatchers("/admin").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth -> oauth.jwt())
            .build();
    }
}
```

**HealthController.java**

```java
@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "Application is running";
    }

    @GetMapping("/admin")
    public String admin() {
        return "Welcome Admin";
    }

    @GetMapping("/user")
    public String user() {
        return "Welcome User";
    }
}
```

The `/health` endpoint is public. The `/admin` endpoint requires the ADMIN role. The `/user` endpoint requires authentication. Configure a trusted JWT issuer in the application before running the API.

## 3. Sample JWT Inspection

A JWT has three dot-separated parts:

```text
header.payload.signature
```

Example decoded header:

```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

Example decoded payload:

```json
{
  "sub": "student1",
  "role": "USER",
  "exp": 1893456000
}
```

- **Header:** Contains token type and signing algorithm.
- **Payload:** Contains claims such as subject, role, and expiry.
- **Signature:** Helps verify that the token has not been changed.

This is only a sample. Do not share a real access token.

## 4. Student Lab Exercises — Completed

### Exercise 1: Configure a public /health endpoint

**Solution:** Add this rule in SecurityConfig.java:

```java
.requestMatchers("/health").permitAll()
```

**Expected result:** Anyone can access /health without logging in.

### Exercise 2: Protect the /user endpoint

**Solution:** Require authentication for all other endpoints:

```java
.anyRequest().authenticated()
```

**Expected result:** A request to /user without a valid token is rejected. A request with a valid token is allowed.

### Exercise 3: Allow only ADMIN to access /admin

**Solution:** Add this rule before anyRequest():

```java
.requestMatchers("/admin").hasRole("ADMIN")
```

**Expected result:** An authenticated ADMIN can access /admin. A USER cannot access it.

### Exercise 4: Identify the parts of a JWT

For the sample token format header.payload.signature:

- **Header:** {"alg":"HS256","typ":"JWT"}
- **Payload:** {"sub":"student1","role":"USER","exp":1893456000}
- **Signature:** The third part, used to verify the token.

**Result:** The JWT contains the token type and algorithm in its header, user information in its payload, and a signature for verification.

## 5. Quick Knowledge Check — Answers

1. **What is the difference between authentication and authorization?**  
   Authentication verifies who the user is. Authorization checks what the user is allowed to access.

2. **Is a JWT payload encrypted by default?**  
   No. A JWT payload is encoded, not encrypted by default. Anyone with the token can decode and read its claims.

3. **Why should tokens not be logged?**  
   Tokens can be used to access protected resources. If logged or exposed, someone else may steal and misuse them.

4. **What is the meaning of least privilege?**  
   Give each user only the minimum permissions needed to perform their work.
