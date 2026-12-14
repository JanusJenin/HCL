package com.janus.exam.persistence.repository;

import com.janus.exam.persistence.entity.ExamTestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamTestJpaRepository extends JpaRepository<ExamTestEntity, Long> {
}
