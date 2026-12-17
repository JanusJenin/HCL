package com.janus.exam.result;

import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.result.dto.BulkEvaluationResponse;
import com.janus.exam.result.dto.EvaluationSummaryResponse;
import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.service.EvaluationServiceImpl;
import com.janus.exam.result.service.SingleAttemptEvaluationWorker;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.test.service.TestAccessValidator;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvaluationServiceImplUnitTest {

    @Mock
    private AttemptRepository attemptRepository;

    @Mock
    private TestRepository testRepository;

    @Mock
    private SingleAttemptEvaluationWorker worker;

    private EvaluationServiceImpl evaluationService;
    private com.janus.exam.test.entity.Test sampleTest;
    private UserPrincipal ownerPrincipal;
    private UserPrincipal otherFacultyPrincipal;

    @BeforeEach
    void setUp() {
        Executor directExecutor = Runnable::run;
        evaluationService = new EvaluationServiceImpl(
                attemptRepository,
                testRepository,
                worker,
                directExecutor,
                new TestAccessValidator()
        );

        AppUser ownerUser = new AppUser();
        ReflectionTestUtils.setField(ownerUser, "id", 10L);
        Faculty ownerFaculty = new Faculty();
        ownerFaculty.setUser(ownerUser);

        sampleTest = new com.janus.exam.test.entity.Test();
        ReflectionTestUtils.setField(sampleTest, "id", 77L);
        sampleTest.setCreatedBy(ownerFaculty);

        ownerPrincipal = createPrincipal(10L, RoleName.FACULTY);
        otherFacultyPrincipal = createPrincipal(99L, RoleName.FACULTY);
    }

    @Test
    void bulkEvaluationIsolatesIndividualFailuresAndReturnsEarlyWhenNonePending() {
        when(testRepository.findByIdWithSections(77L)).thenReturn(Optional.of(sampleTest));
        when(attemptRepository.findUnevaluatedAttemptIdsByTestId(
                77L, List.of(AttemptStatus.SUBMITTED, AttemptStatus.AUTO_SUBMITTED)))
                .thenReturn(List.of());

        BulkEvaluationResponse empty = evaluationService.evaluateTestAttemptsInBulk(77L, ownerPrincipal);
        assertThat(empty.totalQueued()).isZero();
        verifyNoInteractions(worker);

        when(attemptRepository.findUnevaluatedAttemptIdsByTestId(
                77L, List.of(AttemptStatus.SUBMITTED, AttemptStatus.AUTO_SUBMITTED)))
                .thenReturn(List.of(101L, 102L));

        EvaluationSummaryResponse okSummary = new EvaluationSummaryResponse(
                500L, 101L, 77L, "Mocked Test", 1L, "R001", "Student 1",
                AttemptStatus.EVALUATED, EvaluationStatus.COMPLETED,
                5, 4, 3, 1, 1,
                new BigDecimal("12.00"), new BigDecimal("20.00"), new BigDecimal("60.00"),
                true, false, Instant.now());

        when(worker.evaluateAttemptInternal(101L)).thenReturn(okSummary);
        when(worker.evaluateAttemptInternal(102L)).thenThrow(new BadRequestException("Corrupt state"));

        BulkEvaluationResponse response = evaluationService.evaluateTestAttemptsInBulk(77L, ownerPrincipal);
        assertThat(response.totalQueued()).isEqualTo(2);
        assertThat(response.evaluatedCount()).isEqualTo(1);
        assertThat(response.failedCount()).isEqualTo(1);
        assertThat(response.errors().get(0).attemptId()).isEqualTo(102L);
        assertThat(response.errors().get(0).message()).isEqualTo("Corrupt state");
    }

    @Test
    void bulkEvaluationBlocksUnauthorizedFacultyBeforeQueuing() {
        when(testRepository.findByIdWithSections(77L)).thenReturn(Optional.of(sampleTest));

        assertThatThrownBy(() -> evaluationService.evaluateTestAttemptsInBulk(77L, otherFacultyPrincipal))
                .isInstanceOf(ForbiddenOperationException.class);
        verifyNoInteractions(attemptRepository, worker);
    }

    private UserPrincipal createPrincipal(Long userId, RoleName roleName) {
        AppUser u = new AppUser();
        ReflectionTestUtils.setField(u, "id", userId);
        u.setEmail("user" + userId + "@exam.local");
        u.setPasswordHash("hash");
        u.setFullName("User " + userId);
        u.setRole(new Role(roleName, roleName.name()));
        u.setEnabled(true);
        u.setEmailVerified(true);
        return new UserPrincipal(u);
    }
}
