package com.janus.assignment8;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GradeController.class)
class GradeControllerTest {
    @Autowired MockMvc mvc;
    @MockBean GradeService service;

    @Test void returnsGradeFromEndpoint() throws Exception {
        when(service.gradeForStudent(1)).thenReturn("DISTINCTION");
        mvc.perform(get("/api/students/1/grade"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.grade").value("DISTINCTION"));
    }
}