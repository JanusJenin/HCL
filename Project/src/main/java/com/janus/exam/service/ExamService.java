package com.janus.exam.service;

import com.janus.exam.exception.ExamNotAvailableException;
import com.janus.exam.model.AppUser;
import com.janus.exam.model.ExamTest;
import com.janus.exam.model.UserRole;
import com.janus.exam.repository.ExamRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class ExamService {
    private final ExamRepository repository;
    private final Clock clock;

    public ExamService(ExamRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public List<ExamTest> availableTests(AppUser student) {
        requireRole(student, UserRole.STUDENT);
        LocalDateTime now = LocalDateTime.now(clock);
        return repository.findAllTests().stream()
                .filter(test -> test.batch().equals(student.batch()))
                .filter(test -> test.isOpenAt(now))
                .toList();
    }

    public ExamTest getTestForStart(long testId, AppUser student)
            throws ExamNotAvailableException {
        requireRole(student, UserRole.STUDENT);
        ExamTest test = repository.findTestById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Test not found."));
        if (!test.batch().equals(student.batch()) || !test.isOpenAt(LocalDateTime.now(clock))) {
            throw new ExamNotAvailableException("This test is not assigned or is outside its active window.");
        }
        return test;
    }

    public void createTest(ExamTest test, AppUser faculty) {
        requireRole(faculty, UserRole.FACULTY);
        repository.saveTest(test);
    }

    private void requireRole(AppUser user, UserRole expected) {
        if (user == null || user.role() != expected) {
            throw new SecurityException("This action requires the " + expected + " role.");
        }
    }
}
