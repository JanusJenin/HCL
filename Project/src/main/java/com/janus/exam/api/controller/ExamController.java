package com.janus.exam.api.controller;

import com.janus.exam.api.dto.*;
import com.janus.exam.model.*;
import com.janus.exam.repository.ExamRepository;
import com.janus.exam.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ExamController {

    private final ExamService examService;
    private final AttemptService attemptService;
    private final ExamRepository examRepository;

    public ExamController(
            ExamService examService,
            AttemptService attemptService,
            ExamRepository examRepository) {
        this.examService = examService;
        this.attemptService = attemptService;
        this.examRepository = examRepository;
    }

    @GetMapping("/exams")
    public List<StudentSummaryResponse> getAvailableExams(
            @RequestParam(defaultValue = "101") long studentId) {
        AppUser student = demoStudent(studentId);

        return examService.availableTests(student).stream()
                .map(test -> new StudentSummaryResponse(
                        test.id(),
                        test.title(),
                        test.batch(),
                        test.maximumMarks(),
                        test.durationMinutes()))
                .toList();
    }

    @PostMapping("/exams/{examId}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public AttemptResponse startAttempt(
            @PathVariable long examId,
            @Valid @RequestBody StartAttemptRequest request) {
        AppUser student = demoStudent(request.studentId());
        ExamTest test = examService.getTestForStart(examId, student);
        ExamAttempt attempt = attemptService.start(test, student);
        return AttemptResponse.from(attempt);
    }

    @PutMapping("/attempts/{attemptId}/answers")
    public AttemptResponse saveAnswer(
            @PathVariable long attemptId,
            @Valid @RequestBody SaveAnswerRequest request) {
        ExamAttempt attempt = attemptService.saveAnswer(
                attemptId,
                request.studentId(),
                request.questionId(),
                request.selectedAnswers());
        return AttemptResponse.from(attempt);
    }

    @PostMapping("/attempts/{attemptId}/submit")
    public ExamResult submitAttempt(
            @PathVariable long attemptId,
            @Valid @RequestBody StartAttemptRequest request) {
        ExamAttempt attempt = attemptService.submit(
                attemptId, request.studentId(), false);
        ExamTest test = examRepository.findTestById(attempt.testId())
                .orElseThrow(() -> new IllegalArgumentException("Exam not found."));
        return new EvaluationServiceResult(evaluationService()).evaluate(test, attempt);
    }

    private EvaluationService evaluationService() {
        return evaluationService;
    }

    private final EvaluationService evaluationService;

    @org.springframework.beans.factory.annotation.Autowired
    public ExamController(
            ExamService examService,
            AttemptService attemptService,
            ExamRepository examRepository,
            EvaluationService evaluationService) {
        this.examService = examService;
        this.attemptService = attemptService;
        this.examRepository = examRepository;
        this.evaluationService = evaluationService;
    }

    private AppUser demoStudent(long studentId) {
        return new AppUser(studentId, "Demo Student",
                "student" + studentId + "@example.com",
                UserRole.STUDENT, "BIT-2027");
    }
}
