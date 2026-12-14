package com.janus.exam.persistence.repository;

import com.janus.exam.persistence.entity.ExamAttemptEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamAttemptJpaRepository extends JpaRepository<ExamAttemptEntity, Long> {
}
