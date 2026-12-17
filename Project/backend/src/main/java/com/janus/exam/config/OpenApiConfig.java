package com.janus.exam.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Swagger / OpenAPI documentation and JWT Bearer authentication metadata.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI examPlatformOpenApi() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .servers(List.of(new Server().url("/").description("Current Server")))
                .info(new Info()
                        .title("Online Examination & Assessment Platform API")
                        .version("1.0.0")
                        .description("REST API for the Online Examination & Assessment Platform covering authentication, role-based user & batch management, "
                                + "question bank management & CSV import, scheduled tests, batch/student assignments, "
                                + "timed student attempts with autosave/resume & automatic submission, evaluation with negative marking, "
                                + "result publishing, analytics reports, and UTF-8 CSV exports. "
                                + "Protected endpoints require an HTTP Bearer JWT from POST /api/v1/auth/login. "
                                + "All JSON responses use the ApiResponse envelope.")
                        .contact(new Contact().name("Janus Jenin A")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter the JWT access token returned by POST /api/v1/auth/login (without the 'Bearer ' prefix).")));
    }
}
