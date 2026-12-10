package com.janus.exam.repository;

import com.janus.exam.model.ExamAttempt;
import java.util.List;
import java.util.Optional;

public interface AttemptRepository {
    ExamAttempt save(ExamAttempt attempt);
    Optional<ExamAttempt> findById(long id);
    List<ExamAttempt> findAll();
}
