package com.janus.assignment9;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.UUID;

@SpringBootApplication
public class LoggingApplication {
    private static final Logger log = LoggerFactory.getLogger(LoggingApplication.class);
    public static void main(String[] args) { SpringApplication.run(LoggingApplication.class, args); }
    @EventListener(ApplicationReadyEvent.class) public void ready() { log.info("Application started successfully"); }
}

@org.springframework.stereotype.Component
class CorrelationIdFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String supplied = request.getHeader("X-Correlation-ID");
        String id = supplied != null && supplied.matches("[A-Za-z0-9-]{1,64}") ? supplied : UUID.randomUUID().toString();
        MDC.put("correlationId", id);
        response.setHeader("X-Correlation-ID", id);
        try {
            chain.doFilter(request, response);
            log.info("Request completed method={} path={} status={}", request.getMethod(), request.getRequestURI(), response.getStatus());
        } finally { MDC.remove("correlationId"); }
    }
}

@RestController
@RequestMapping("/api")
class DemoLogController {
    private static final Logger log = LoggerFactory.getLogger(DemoLogController.class);
    @GetMapping("/demo") String demo() { log.info("Demo endpoint called"); return "Logging demo"; }
    @GetMapping("/validate") String validate(@RequestParam int quantity) {
        if (quantity <= 0) {
            log.warn("Validation failed field=quantity reason=must-be-positive");
            throw new IllegalArgumentException("Quantity must be positive");
        }
        return "Valid quantity";
    }
    @GetMapping("/failure") String failure() {
        try { throw new IllegalStateException("Sample internal failure"); }
        catch (IllegalStateException ex) {
            log.error("Service operation failed operation=sample", ex);
            throw ex;
        }
    }
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) String badRequest() { return "Invalid request"; }
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) String serverError() { return "Request failed"; }
}
