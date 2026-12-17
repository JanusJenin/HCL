package com.janus.exam.result.service;

import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.evaluation.NegativeMarkingStrategy;
import com.janus.exam.attempt.evaluation.QuestionEvaluator;
import com.janus.exam.attempt.evaluation.ScoringStrategy;
import com.janus.exam.attempt.evaluation.StandardScoringStrategy;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.result.dto.EvaluationSummaryResponse;
import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.entity.Result;
import com.janus.exam.result.repository.ResultRepository;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.entity.TestQuestion;
import com.janus.exam.test.repository.TestQuestionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Evaluates a single submitted/auto-submitted attempt inside an isolated pessimistic-locked transaction.
 * Used both for direct single-attempt evaluation and CompletableFuture bulk worker tasks.
 */
@Component
public class SingleAttemptEvaluationWorker {

    private final AttemptRepository attemptRepository;
    private final AttemptAnswerRepository answerRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;
    private final QuestionEvaluator questionEvaluator;
    private final StandardScoringStrategy standardScoringStrategy;
    private final NegativeMarkingStrategy negativeMarkingStrategy;

    public SingleAttemptEvaluationWorker(
            AttemptRepository attemptRepository,
            AttemptAnswerRepository answerRepository,
            TestQuestionRepository testQuestionRepository,
            QuestionRepository questionRepository,
            ResultRepository resultRepository,
            QuestionEvaluator questionEvaluator,
            StandardScoringStrategy standardScoringStrategy,
            NegativeMarkingStrategy negativeMarkingStrategy
    ) {
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.testQuestionRepository = testQuestionRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
        this.questionEvaluator = questionEvaluator;
        this.standardScoringStrategy = standardScoringStrategy;
        this.negativeMarkingStrategy = negativeMarkingStrategy;
    }

    @Transactional
    public EvaluationSummaryResponse evaluateAttemptInternal(Long attemptId) {
        Attempt attempt = attemptRepository.findByIdForUpdate(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));

        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("Cannot evaluate an IN_PROGRESS attempt before submission");
        }
        if (attempt.getStatus() == AttemptStatus.EVALUATED || resultRepository.existsByAttemptId(attemptId)) {
            throw new DuplicateResourceException("Attempt " + attemptId + " has already been evaluated");
        }

        Test test = attempt.getTest();
        ScoringStrategy strategy = test.isNegativeMarkingEnabled()
                ? negativeMarkingStrategy
                : standardScoringStrategy;

        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(test.getId());
        if (mappedQuestions.isEmpty()) {
            throw new BadRequestException("Test has no configured questions to evaluate");
        }

        List<Long> questionIds = mappedQuestions.stream()
                .map(tq -> tq.getQuestion().getId())
                .distinct()
                .toList();
        Map<Long, QuestionEntity> questionMap = questionRepository.findAllWithOptionsByIdIn(questionIds)
                .stream()
                .collect(Collectors.toMap(QuestionEntity::getId, Function.identity()));

        Map<Long, AttemptAnswer> answerByTqId = answerRepository.findByAttemptId(attemptId)
                .stream()
                .collect(Collectors.toMap(a -> a.getTestQuestion().getId(), Function.identity()));

        int totalQuestions = mappedQuestions.size();
        int attemptedQuestions = 0;
        int correctAnswers = 0;
        int incorrectAnswers = 0;
        int unansweredQuestions = 0;
        BigDecimal obtainedMarks = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        List<AttemptAnswer> updatedAnswers = new ArrayList<>();

        for (TestQuestion tq : mappedQuestions) {
            AttemptAnswer answer = answerByTqId.get(tq.getId());
            Set<Long> selectedIds = parseSelectedIds(answer != null ? answer.getSelectedOptionIds() : null);
            boolean answered = !selectedIds.isEmpty();

            QuestionEntity qe = questionMap.get(tq.getQuestion().getId());
            boolean correct = answered && questionEvaluator.isCorrect(qe, selectedIds);
            BigDecimal awarded = strategy.score(answered, correct, tq.getMarks(), tq.getNegativeMarks());

            if (!answered) {
                unansweredQuestions++;
            } else {
                attemptedQuestions++;
                if (correct) {
                    correctAnswers++;
                } else {
                    incorrectAnswers++;
                }
            }
            obtainedMarks = obtainedMarks.add(awarded);

            if (answer != null) {
                answer.setCorrect(answered ? correct : null);
                answer.setMarksAwarded(awarded);
                updatedAnswers.add(answer);
            }
        }

        if (!updatedAnswers.isEmpty()) {
            answerRepository.saveAll(updatedAnswers);
        }

        BigDecimal totalMarks = test.getTotalMarks().setScale(2, RoundingMode.HALF_UP);
        BigDecimal percentage = totalMarks.compareTo(BigDecimal.ZERO) > 0
                ? obtainedMarks.multiply(BigDecimal.valueOf(100)).divide(totalMarks, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        boolean passed = obtainedMarks.compareTo(test.getPassingMarks()) >= 0;

        Instant evaluatedAt = Instant.now();
        Result result = new Result();
        result.setAttempt(attempt);
        result.setTest(test);
        result.setStudent(attempt.getStudent());
        result.setTotalQuestions(totalQuestions);
        result.setAttemptedQuestions(attemptedQuestions);
        result.setCorrectAnswers(correctAnswers);
        result.setIncorrectAnswers(incorrectAnswers);
        result.setUnansweredQuestions(unansweredQuestions);
        result.setObtainedMarks(obtainedMarks);
        result.setTotalMarks(totalMarks);
        result.setPercentage(percentage);
        result.setPassed(passed);
        result.setEvaluationStatus(EvaluationStatus.COMPLETED);
        result.setPublished(false);
        result.setEvaluatedAt(evaluatedAt);

        Result savedResult = resultRepository.save(result);

        // Transition status to EVALUATED only after Result is successfully persisted
        attempt.setStatus(AttemptStatus.EVALUATED);
        attemptRepository.save(attempt);

        return new EvaluationSummaryResponse(
                savedResult.getId(),
                attempt.getId(),
                test.getId(),
                test.getTitle(),
                attempt.getStudent().getId(),
                attempt.getStudent().getRollNumber(),
                attempt.getStudent().getUser().getFullName(),
                attempt.getStatus(),
                savedResult.getEvaluationStatus(),
                savedResult.getTotalQuestions(),
                savedResult.getAttemptedQuestions(),
                savedResult.getCorrectAnswers(),
                savedResult.getIncorrectAnswers(),
                savedResult.getUnansweredQuestions(),
                savedResult.getObtainedMarks(),
                savedResult.getTotalMarks(),
                savedResult.getPercentage(),
                savedResult.isPassed(),
                savedResult.isPublished(),
                savedResult.getEvaluatedAt()
        );
    }

    private Set<Long> parseSelectedIds(String raw) {
        if (raw == null || raw.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());
    }
}
