package com.janus.exam.app;

import com.janus.exam.model.*;
import com.janus.exam.repository.*;
import com.janus.exam.service.*;
import com.janus.exam.strategy.NegativeMarkingStrategy;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class ExaminationApp {
    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        ExamRepository examRepository = new InMemoryExamRepository();
        AttemptRepository attemptRepository = new InMemoryAttemptRepository();
        ExamTest demoTest = createDemoTest();
        examRepository.saveTest(demoTest);

        var student = new AppUser(101, "Janus Student", "student@example.com",
                UserRole.STUDENT, "BIT-2027");
        var examService = new ExamService(examRepository, clock);
        var attemptService = new AttemptService(attemptRepository, clock);
        var evaluationService = new EvaluationService(new NegativeMarkingStrategy(), clock);

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("ONLINE EXAMINATION & ASSESSMENT PLATFORM");
            System.out.println("----------------------------------------");
            System.out.println("Signed in as: " + student.name() + " (" + student.role() + ")");
            System.out.println("\nAvailable tests:");

            examService.availableTests(student).forEach(test ->
                    System.out.printf("%d. %s | %d marks | %d minutes%n",
                            test.id(), test.title(), test.maximumMarks(), test.durationMinutes()));

            System.out.print("\nEnter test ID to start: ");
            long testId = Long.parseLong(scanner.nextLine().strip());
            ExamTest test = examService.getTestForStart(testId, student);
            ExamAttempt attempt = attemptService.start(test, student);

            System.out.println("\nAttempt ID: " + attempt.id());
            System.out.println("Questions are randomised for this attempt.");
            System.out.println("The answer key is hidden until submission.");

            for (Question question : attempt.questionOrder().values()) {
                System.out.printf("%nQ%d. %s (%d marks)%n",
                        question.id(), question.prompt(), question.marks());
                for (int i = 0; i < question.options().size(); i++) {
                    System.out.printf("  %d) %s%n", i + 1, question.options().get(i));
                }
                System.out.print("Enter option number(s), comma separated, or press Enter to skip: ");
                String input = scanner.nextLine().strip();
                if (input.isBlank()) {
                    continue;
                }

                Set<String> selected = Arrays.stream(input.split(","))
                        .map(String::strip)
                        .map(value -> {
                            int index = Integer.parseInt(value) - 1;
                            if (index < 0 || index >= question.options().size()) {
                                throw new IllegalArgumentException("Option number is out of range.");
                            }
                            return question.options().get(index);
                        })
                        .collect(Collectors.toSet());

                attempt = attemptService.saveAnswer(attempt.id(), student.id(),
                        question.id(), selected);
                System.out.println("Answer saved.");
            }

            attempt = attemptService.submit(attempt.id(), student.id(), false);
            System.out.println("\nSubmitting attempt and evaluating answers...");
            ExamResult result = evaluationService.evaluateAsync(test, attempt).join();
            System.out.println(new ResultReport().result(result).build());

            System.out.println("ANSWER REVIEW");
            for (Question question : attempt.questionOrder().values()) {
                AttemptAnswer answer = attempt.answers().get(question.id());
                System.out.printf("Q%d | Your answer: %s | Correct answer: %s | %s%n",
                        question.id(),
                        answer == null ? "Not answered" : answer.selectedAnswers(),
                        question.correctAnswers(),
                        QuestionEvaluator.isCorrect(question, answer) ? "Correct" : "Incorrect");
            }
            System.out.println("\nResult is available in this demonstration after submission.");
        } catch (NumberFormatException exception) {
            System.out.println("Please enter a valid number.");
        } catch (Exception exception) {
            System.out.println("Unable to complete the exam: " + exception.getMessage());
        }
    }

    private static ExamTest createDemoTest() {
        var questions = List.<Question>of(
                QuestionFactory.create(QuestionType.MCQ, 1,
                        "Which Java feature is used to define immutable data carriers?",
                        List.of("Interface", "Record", "Thread", "Package"),
                        Set.of("Record"), "java", 2, 2),
                QuestionFactory.create(QuestionType.MULTI_SELECT, 2,
                        "Which of these are Java collection interfaces?",
                        List.of("List", "ArrayList", "Set", "HashMap"),
                        Set.of("List", "Set"), "collections", 3, 3),
                QuestionFactory.create(QuestionType.TRUE_FALSE, 3,
                        "A sealed interface restricts which classes can implement it.",
                        List.of("True", "False"), Set.of("True"), "java", 2, 2),
                QuestionFactory.create(QuestionType.MCQ, 4,
                        "Which SQL clause filters grouped rows?",
                        List.of("WHERE", "ORDER BY", "HAVING", "LIMIT"),
                        Set.of("HAVING"), "sql", 3, 3)
        );
        var section = new TestSection(11, "Java and SQL Fundamentals", 10, questions);
        LocalDateTime now = LocalDateTime.now();
        return new ExamTest(101, "Java & SQL Assessment", "BIT-2027",
                now.minusMinutes(5), now.plusHours(2), List.of(section), 1);
    }
}
