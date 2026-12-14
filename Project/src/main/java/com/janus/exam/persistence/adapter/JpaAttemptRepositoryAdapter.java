package com.janus.exam.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.model.ExamAttempt;
import com.janus.exam.persistence.entity.ExamAttemptEntity;
import com.janus.exam.persistence.repository.ExamAttemptJpaRepository;
import com.janus.exam.repository.AttemptRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaAttemptRepositoryAdapter implements AttemptRepository {

    private final ExamAttemptJpaRepository repository;
    private final ObjectMapper objectMapper;

    public JpaAttemptRepositoryAdapter(
            ExamAttemptJpaRepository repository,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public ExamAttempt save(ExamAttempt attempt) {
        try {
            String payload = objectMapper.writeValueAsString(attempt);
            repository.save(new ExamAttemptEntity(attempt.id(), payload));
            return attempt;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not store attempt data.", exception);
        }
    }

    @Override
    public Optional<ExamAttempt> findById(long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ExamAttempt> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private ExamAttempt toDomain(ExamAttemptEntity entity) {
        try {
            return objectMapper.readValue(entity.getPayload(), ExamAttempt.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not read stored attempt data.", exception);
        }
    }
}
