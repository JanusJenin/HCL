package com.janus.exam.repository;

import com.janus.exam.model.ExamTest;
import com.janus.exam.model.Question;
import java.util.List;
import java.util.Optional;

public interface ExamRepository {
    List<ExamTest> findAllTests();
    Optional<ExamTest> findTestById(long id);
    List<Question> findAllQuestions();
    void saveTest(ExamTest test);
}
