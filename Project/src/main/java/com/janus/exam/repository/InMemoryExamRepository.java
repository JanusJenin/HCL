package com.janus.exam.repository;

import com.janus.exam.model.ExamTest;
import com.janus.exam.model.Question;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryExamRepository implements ExamRepository {
    private final Map<Long, ExamTest> tests = new ConcurrentHashMap<>();

    @Override
    public List<ExamTest> findAllTests() {
        return List.copyOf(tests.values());
    }

    @Override
    public Optional<ExamTest> findTestById(long id) {
        return Optional.ofNullable(tests.get(id));
    }

    @Override
    public List<Question> findAllQuestions() {
        return tests.values().stream()
                .flatMap(test -> test.sections().stream())
                .flatMap(section -> section.questions().stream())
                .distinct()
                .toList();
    }

    @Override
    public void saveTest(ExamTest test) {
        tests.put(test.id(), test);
    }
}
