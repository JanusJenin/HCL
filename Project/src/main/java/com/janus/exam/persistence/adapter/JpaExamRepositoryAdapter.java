package com.janus.exam.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.model.ExamTest;
import com.janus.exam.model.Question;
import com.janus.exam.persistence.entity.ExamTestEntity;
import com.janus.exam.persistence.repository.ExamTestJpaRepository;
import com.janus.exam.repository.ExamRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaExamRepositoryAdapter implements ExamRepository {

    private final ExamTestJpaRepository repository;
    private final ObjectMapper objectMapper;

    public JpaExamRepositoryAdapter(
            ExamTestJpaRepository repository,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ExamTest> findAllTests() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<ExamTest> findTestById(long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Question> findAllQuestions() {
        return findAllTests().stream()
                .flatMap(test -> test.sections().stream())
                .flatMap(section -> section.questions().stream())
                .distinct()
                .toList();
    }

    @Override
    public void saveTest(ExamTest test) {
        try {
            String payload = objectMapper.writeValueAsString(test);
            repository.save(new ExamTestEntity(test.id(), payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not store exam data.", exception);
        }
    }

    private ExamTest toDomain(ExamTestEntity entity) {
        try {
            return objectMapper.readValue(entity.getPayload(), ExamTest.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not read stored exam data.", exception);
        }
    }
}
