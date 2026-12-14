package com.janus.exam.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.janus.exam.model.*;
import com.janus.exam.repository.AttemptRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentApiApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AttemptRepository attemptRepository;

    @Test
    void availableExamsEndpointReturnsDemoExam() throws Exception {
        mockMvc.perform(get("/api/exams").param("studentId", "101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101))
                .andExpect(jsonPath("$[0].title").value("Java & SQL Assessment"));
    }

    @Test
    void jpaRepositoryStoresAndReadsAnAttemptWithQuestionTypes() {
        LocalDateTime startedAt = LocalDateTime.now();
        Question question = QuestionFactory.create(
                QuestionType.MCQ,
                901,
                "Which keyword creates a class?",
                List.of("class", "package"),
                Set.of("class"),
                "java",
                2,
                1);

        ExamAttempt attempt = new ExamAttempt(
                9001,
                101,
                101,
                startedAt,
                startedAt.plusMinutes(10),
                Map.of(question.id(), question),
                Map.of(question.id(), new AttemptAnswer(question.id(), Set.of("class"))),
                AttemptStatus.IN_PROGRESS);

        attemptRepository.save(attempt);

        ExamAttempt restored = attemptRepository.findById(9001).orElseThrow();

        assertThat(restored.studentId()).isEqualTo(101);
        assertThat(restored.answers()).containsKey(901L);
        assertInstanceOf(McqQuestion.class, restored.questionOrder().get(901L));
    }
}
