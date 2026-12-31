# Module 8 — Logging and Monitoring

## Learning Outcome
Understand application behavior using logs and monitoring tools while protecting sensitive information.

## 1. Core Notes

- **Logging** records important events that happen inside an application.
- SLF4J is a logging facade and Logback is a common logging implementation in Spring Boot.
- Log levels are TRACE, DEBUG, INFO, WARN, and ERROR.
- Use INFO for normal important events, WARN for unexpected situations that can continue, and ERROR for failures.
- Structured logs use consistent details such as timestamp, level, service name, request ID, and event.
- Never log passwords, access tokens, payment details, or unnecessary personal information.
- Spring Boot Actuator provides health and metrics endpoints.
- Monitor availability, response time, error rate, and resource usage.
- Expose only the Actuator endpoints needed by the application and protect sensitive operational details.

## 2. Simple SLF4J Example

**StudentService.java**

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private static final Logger log =
            LoggerFactory.getLogger(StudentService.class);

    public String getStudentName() {
        log.info("Fetching student details");
        return "Asha";
    }

    public void validateMark(int mark) {
        if (mark < 0 || mark > 100) {
            log.warn("Student mark validation failed");
            throw new IllegalArgumentException("Invalid mark");
        }
        log.info("Student mark validated");
    }
}
```

The log messages describe the event without printing private student details.

## 3. Add a Request ID to Logs

A request ID helps connect log messages belonging to one API request.

**RequestIdFilter.java**

```java
import java.io.IOException;
import java.util.UUID;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RequestIdFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        try {
            MDC.put("requestId", requestId);
            response.setHeader("X-Request-ID", requestId);
            chain.doFilter(request, response);
        } finally {
            MDC.remove("requestId");
        }
    }
}
```

Add this pattern to `src/main/resources/application.properties`:

```properties
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} %-5level [%X{requestId}] %logger{36} - %msg%n
```

**Explanation:** The filter creates one ID for each request. The logging pattern prints the ID so messages from the same request can be traced.

## 4. Student Lab Exercises — Solutions

### Exercise 1: Choose suitable log levels

| Event | Suitable level | Reason |
|---|---|---|
| Application started successfully | INFO | Normal important event |
| Invalid form input | WARN | Unexpected input, application can continue |
| Database connection unavailable | ERROR | Important operation has failed |
| Detailed developer debugging | DEBUG | Used during development |

### Exercise 2: Production-readiness checklist for Actuator

- Enable only required endpoints, such as health and metrics.
- Do not expose environment variables or configuration details publicly.
- Secure operational endpoints with authentication and authorization.
- Use HTTPS in production.
- Restrict access to monitoring tools and administrators.
- Review logs to ensure passwords and tokens are not recorded.
- Configure alerts for application downtime, high latency, and repeated errors.

Example configuration:

```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when_authorized
```

The exact access rules should also be configured in Spring Security.

## 5. Four Useful Production Indicators

1. **Availability:** Whether the application is running and reachable.
2. **Latency:** How long an API request takes.
3. **Error rate:** How many requests fail.
4. **Resource utilization:** CPU, memory, and other resource usage.

## 6. Quick Knowledge Check — Answers

1. **Why is logging a password unsafe?**  
   Logs may be viewed or copied by other people. A leaked password can allow unauthorized access.

2. **When should WARN be used instead of ERROR?**  
   Use WARN for an unexpected condition that does not stop the application from continuing. Use ERROR for a failure that prevents an operation from completing.

3. **Name four useful production indicators.**  
   Availability, latency, error rate, and resource utilization.

**Result:** Proper logging and monitoring help developers find problems and maintain a secure, reliable application.
