package com.janus.exam.repository;

import com.janus.exam.model.ExamAttempt;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAttemptRepository implements AttemptRepository {
    private final Map<Long, ExamAttempt> attempts = new ConcurrentHashMap<>();

    @Override
    public ExamAttempt save(ExamAttempt attempt) {
        attempts.put(attempt.id(), attempt);
        return attempt;
    }

    @Override
    public Optional<ExamAttempt> findById(long id) {
        return Optional.ofNullable(attempts.get(id));
    }

    @Override
    public List<ExamAttempt> findAll() {
        return List.copyOf(attempts.values());
    }
}
