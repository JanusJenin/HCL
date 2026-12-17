package com.janus.exam.test.service;

import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.AssignedTestSummaryResponse;
import com.janus.exam.test.dto.TestAssignmentResponse;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.entity.TestAssignment;
import com.janus.exam.test.entity.TestStatus;
import com.janus.exam.test.repository.TestAssignmentRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.user.entity.Batch;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.entity.Student;
import com.janus.exam.user.repository.BatchRepository;
import com.janus.exam.user.repository.StudentRepository;
import com.janus.exam.user.service.FacultyCreatorResolver;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements examination assignment to batches and individual students, duplicate protection,
 * safe removal, and student active-window test retrieval.
 */
@Service
public class TestAssignmentServiceImpl implements TestAssignmentService {

    private final TestRepository testRepository;
    private final TestAssignmentRepository assignmentRepository;
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final AttemptRepository attemptRepository;
    private final FacultyCreatorResolver facultyCreatorResolver;
    private final TestAccessValidator testAccessValidator;

    public TestAssignmentServiceImpl(
            TestRepository testRepository,
            TestAssignmentRepository assignmentRepository,
            BatchRepository batchRepository,
            StudentRepository studentRepository,
            AttemptRepository attemptRepository,
            FacultyCreatorResolver facultyCreatorResolver,
            TestAccessValidator testAccessValidator
    ) {
        this.testRepository = testRepository;
        this.assignmentRepository = assignmentRepository;
        this.batchRepository = batchRepository;
        this.studentRepository = studentRepository;
        this.attemptRepository = attemptRepository;
        this.facultyCreatorResolver = facultyCreatorResolver;
        this.testAccessValidator = testAccessValidator;
    }

    @Override
    @Transactional
    public List<TestAssignmentResponse> assignTest(Long testId, Long currentUserId, AssignTestRequest request) {
        return assignTestInternal(testId, currentUserId, null, request);
    }

    @Override
    @Transactional
    public List<TestAssignmentResponse> assignTest(Long testId, UserPrincipal principal, AssignTestRequest request) {
        return assignTestInternal(testId, principal.getUserId(), principal, request);
    }

    private List<TestAssignmentResponse> assignTestInternal(
            Long testId,
            Long currentUserId,
            UserPrincipal principal,
            AssignTestRequest request
    ) {
        Set<Long> batchIds = request.batchIds() == null
                ? Set.of()
                : new LinkedHashSet<>(request.batchIds());
        Set<Long> studentIds = request.studentIds() == null
                ? Set.of()
                : new LinkedHashSet<>(request.studentIds());

        if (batchIds.isEmpty() && studentIds.isEmpty()) {
            throw new BadRequestException("At least one batchId or studentId must be provided");
        }

        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        if (principal != null) {
            testAccessValidator.requireAdminOrTestOwner(test, principal);
        }
        if (test.getStatus() != TestStatus.PUBLISHED) {
            throw new BadRequestException("Only PUBLISHED tests can be assigned");
        }

        Faculty assigner = facultyCreatorResolver.resolveCreator(currentUserId);
        List<TestAssignment> toSave = new ArrayList<>();

        for (Long batchId : batchIds) {
            if (batchId == null) {
                throw new BadRequestException("Batch ID must not be null");
            }
            Batch batch = batchRepository.findById(batchId)
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + batchId));
            if (!batch.isActive()) {
                throw new BadRequestException("Cannot assign test to an inactive batch: " + batch.getCode());
            }
            if (assignmentRepository.existsByTestIdAndBatchId(testId, batchId)) {
                throw new DuplicateResourceException("Test is already assigned to batch: " + batch.getCode());
            }
            TestAssignment assignment = new TestAssignment();
            assignment.setTest(test);
            assignment.setBatch(batch);
            assignment.setAssignedBy(assigner);
            toSave.add(assignment);
        }

        for (Long studentId : studentIds) {
            if (studentId == null) {
                throw new BadRequestException("Student ID must not be null");
            }
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
            if (!student.getUser().isEnabled()) {
                throw new BadRequestException("Cannot assign test to a disabled student account: " + student.getRollNumber());
            }
            if (!student.getBatch().isActive()) {
                throw new BadRequestException("Student belongs to an inactive batch: " + student.getBatch().getCode());
            }
            if (assignmentRepository.existsByTestIdAndStudentId(testId, studentId)) {
                throw new DuplicateResourceException("Test is already assigned to student: " + student.getRollNumber());
            }
            TestAssignment assignment = new TestAssignment();
            assignment.setTest(test);
            assignment.setStudent(student);
            assignment.setAssignedBy(assigner);
            toSave.add(assignment);
        }

        List<TestAssignment> saved = assignmentRepository.saveAll(toSave);
        return saved.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestAssignmentResponse> getAssignmentsForTest(Long testId, UserPrincipal principal) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        testAccessValidator.requireAdminOrTestOwner(test, principal);
        return assignmentRepository.findByTestIdWithDetails(testId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestAssignmentResponse> getAssignmentsForStudent(Long studentId, UserPrincipal principal) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        return assignmentRepository.findAssignmentsForStudent(student.getId(), student.getBatch().getId())
                .stream()
                .filter(ta -> principal.getRole() == RoleName.ADMIN
                        || ta.getTest().getCreatedBy().getUser().getId().equals(principal.getUserId()))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void removeAssignment(Long testId, Long assignmentId, UserPrincipal principal) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        testAccessValidator.requireAdminOrTestOwner(test, principal);

        TestAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + assignmentId));

        if (!assignment.getTest().getId().equals(testId)) {
            throw new ResourceNotFoundException("Assignment " + assignmentId + " does not belong to test " + testId);
        }

        if (assignment.getStudent() != null
                && attemptRepository.existsByTestIdAndStudentId(testId, assignment.getStudent().getId())) {
            throw new BadRequestException("Cannot remove assignment after the student has started an attempt");
        }
        if (assignment.getBatch() != null
                && attemptRepository.existsByTestIdAndStudentBatchId(testId, assignment.getBatch().getId())) {
            throw new BadRequestException("Cannot remove batch assignment after students in the batch have started attempts");
        }

        assignmentRepository.delete(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignedTestSummaryResponse> getMyActiveAssignedTests(Long currentUserId) {
        Student student = studentRepository.findByUserIdWithDetails(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user"));

        Instant now = Instant.now();
        List<TestAssignment> assignments = assignmentRepository.findAssignmentsForStudent(
                student.getId(), student.getBatch().getId());

        // Deduplicate if a student is assigned both via their batch and directly
        Map<Long, Test> uniqueActiveTests = new LinkedHashMap<>();
        for (TestAssignment assignment : assignments) {
            Test test = assignment.getTest();
            if (test.getStatus() == TestStatus.PUBLISHED
                    && !now.isBefore(test.getStartTime())
                    && !now.isAfter(test.getEndTime())) {
                uniqueActiveTests.putIfAbsent(test.getId(), test);
            }
        }

        return uniqueActiveTests.values().stream()
                .map(test -> new AssignedTestSummaryResponse(
                        test.getId(),
                        test.getTitle(),
                        test.getDescription(),
                        test.getSubject(),
                        test.getInstructions(),
                        test.getDurationMinutes(),
                        test.getStartTime(),
                        test.getEndTime(),
                        test.getTotalMarks(),
                        test.getPassingMarks(),
                        test.isNegativeMarkingEnabled(),
                        test.isRandomizeQuestions(),
                        attemptRepository.existsByTestIdAndStudentId(test.getId(), student.getId())
                ))
                .toList();
    }

    private TestAssignmentResponse toResponse(TestAssignment assignment) {
        Test test = assignment.getTest();
        Batch batch = assignment.getBatch();
        Student student = assignment.getStudent();
        String targetType = student != null ? "STUDENT" : "BATCH";

        return new TestAssignmentResponse(
                assignment.getId(),
                test.getId(),
                test.getTitle(),
                test.getStatus(),
                targetType,
                batch != null ? batch.getId() : null,
                batch != null ? batch.getCode() : null,
                batch != null ? batch.getName() : null,
                student != null ? student.getId() : null,
                student != null ? student.getRollNumber() : null,
                student != null ? student.getUser().getFullName() : null,
                assignment.getAssignedBy().getUser().getFullName(),
                assignment.getAssignedAt()
        );
    }
}
