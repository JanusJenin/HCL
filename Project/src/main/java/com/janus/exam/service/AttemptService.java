package com.janus.exam.service;

import com.janus.exam.exception.AttemptClosedException;
import com.janus.exam.exception.InvalidAnswerException;
import com.janus.exam.model.*;
import com.janus.exam.repository.AttemptRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class AttemptService {
    private final AttemptRepository repository;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private final AtomicLong ids = new AtomicLong(5000);

    public AttemptService(AttemptRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public ExamAttempt start(ExamTest test, AppUser student) {
        if (student == null || student.role() != UserRole.STUDENT
                || !student.batch().equals(test.batch())) {
            throw new SecurityException("Student is not assigned to this test.");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        var questions = new ArrayList<Question>();
        test.sections().forEach(section -> questions.addAll(section.questions()));
        java.util.Collections.shuffle(questions, random);

        Map<Long, Question> order = new LinkedHashMap<>();
        questions.forEach(question -> order.put(question.id(), question));
        LocalDateTime deadline = now.plusMinutes(test.durationMinutes());
        if (deadline.isAfter(test.closesAt())) {
            deadline = test.closesAt();
        }
        return repository.save(new ExamAttempt(ids.incrementAndGet(), test.id(), student.id(),
                now, deadline, order, Map.of(), AttemptStatus.IN_PROGRESS));
    }

    public ExamAttempt saveAnswer(long attemptId, long studentId, long questionId,
                                   java.util.Set<String> selectedAnswers) {
        ExamAttempt attempt = getOwnedAttempt(attemptId, studentId);
        ensureOpen(attempt);
        Question question = attempt.questionOrder().get(questionId);
        if (question == null) {
            throw new InvalidAnswerException("Question does not belong to this attempt.");
        }
        if (selectedAnswers == null || selectedAnswers.isEmpty()
                || !question.options().containsAll(selectedAnswers)) {
            throw new InvalidAnswerException("Select one or more valid options.");
        }
        return repository.save(attempt.withAnswer(new AttemptAnswer(questionId, selectedAnswers)));
    }

    public ExamAttempt getResumableAttempt(long attemptId, long studentId) {
        ExamAttempt attempt = getOwnedAttempt(attemptId, studentId);
        ensureOpen(attempt);
        return attempt;
    }

    public ExamAttempt submit(long attemptId, long studentId, boolean automatic) {
        ExamAttempt attempt = getOwnedAttempt(attemptId, studentId);
        if (attempt.status() != AttemptStatus.IN_PROGRESS) {
            throw new AttemptClosedException("Attempt has already been submitted.");
        }
        boolean expired = !LocalDateTime.now(clock).isBefore(attempt.deadline());
        AttemptStatus status = (automatic || expired)
                ? AttemptStatus.AUTO_SUBMITTED : AttemptStatus.SUBMITTED;
        return repository.save(attempt.withStatus(status));
    }

    private ExamAttempt getOwnedAttempt(long attemptId, long studentId) {
        ExamAttempt attempt = repository.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found."));
        if (attempt.studentId() != studentId) {
            throw new SecurityException("Attempt belongs to another student.");
        }
        return attempt;
    }

    private void ensureOpen(ExamAttempt attempt) {
        if (attempt.status() != AttemptStatus.IN_PROGRESS) {
            throw new AttemptClosedException("Attempt is already closed.");
        }
        if (!LocalDateTime.now(clock).isBefore(attempt.deadline())) {
            repository.save(attempt.withStatus(AttemptStatus.AUTO_SUBMITTED));
            throw new AttemptClosedException("Time expired. Attempt was auto-submitted.");
        }
    }
}
