package com.janus.exam.question.repository;

import com.janus.exam.question.entity.QuestionOption;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for QuestionOption entities.
 */
public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {

    List<QuestionOption> findByQuestionIdOrderByDisplayOrderAsc(Long questionId);
}
