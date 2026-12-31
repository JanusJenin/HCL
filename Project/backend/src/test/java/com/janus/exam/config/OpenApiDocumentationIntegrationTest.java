package com.janus.exam.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiDocumentationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void openApiSpecExposesBearerAuthPublicAuthRoutesCsvBinarySchemasAndAllModules() throws Exception {
        MvcResult apiDocsRes = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(apiDocsRes.getResponse().getContentAsString());

        JsonNode bearerAuth = root.path("components").path("securitySchemes").path("bearerAuth");
        assertThat(bearerAuth.path("type").asText()).isEqualTo("http");
        assertThat(bearerAuth.path("scheme").asText()).isEqualTo("bearer");
        assertThat(bearerAuth.path("bearerFormat").asText()).isEqualTo("JWT");

        // Public endpoints clear global bearerAuth security requirement
        JsonNode loginSecurity = root.path("paths").path("/api/v1/auth/login").path("post").path("security");
        assertThat(loginSecurity.isArray()).isTrue();
        assertThat(loginSecurity).isEmpty();

        JsonNode registerSecurity = root.path("paths").path("/api/v1/auth/register").path("post").path("security");
        assertThat(registerSecurity.isArray()).isTrue();
        assertThat(registerSecurity).isEmpty();

        JsonNode verifySecurity = root.path("paths").path("/api/v1/auth/verify-email").path("post").path("security");
        assertThat(verifySecurity.isArray()).isTrue();
        assertThat(verifySecurity).isEmpty();

        JsonNode resendSecurity = root.path("paths").path("/api/v1/auth/resend-otp").path("post").path("security");
        assertThat(resendSecurity.isArray()).isTrue();
        assertThat(resendSecurity).isEmpty();

        // CSV export documents text/csv binary response schema
        JsonNode csvSchema = root.path("paths")
                .path("/api/v1/tests/{testId}/analytics/export/results")
                .path("get")
                .path("responses")
                .path("200")
                .path("content")
                .path("text/csv")
                .path("schema");
        assertThat(csvSchema.path("type").asText()).isEqualTo("string");
        assertThat(csvSchema.path("format").asText()).isEqualTo("binary");

        // Verify all major endpoint groups exist
        assertThat(root.path("paths").size()).isGreaterThanOrEqualTo(60);
    }
}
