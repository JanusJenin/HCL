package com.janus.exam.test.service;

import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.AssignedTestSummaryResponse;
import com.janus.exam.test.dto.TestAssignmentResponse;
import java.util.List;

/**
 * Service contract for assigning published tests to batches/students and querying assigned exams.
 */
public interface TestAssignmentService {

    List<TestAssignmentResponse> assignTest(Long testId, Long currentUserId, AssignTestRequest request);

    List<TestAssignmentResponse> assignTest(Long testId, UserPrincipal principal, AssignTestRequest request);

    List<TestAssignmentResponse> getAssignmentsForTest(Long testId, UserPrincipal principal);

    List<TestAssignmentResponse> getAssignmentsForStudent(Long studentId, UserPrincipal principal);

    void removeAssignment(Long testId, Long assignmentId, UserPrincipal principal);

    List<AssignedTestSummaryResponse> getMyActiveAssignedTests(Long currentUserId);
}
