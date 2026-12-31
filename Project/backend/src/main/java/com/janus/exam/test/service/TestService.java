package com.janus.exam.test.service;

import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.dto.AddQuestionsByFilterRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestDetailResponse;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestSectionRequest;
import com.janus.exam.test.dto.TestSummaryResponse;
import com.janus.exam.test.dto.UpdateTestRequest;
import com.janus.exam.test.entity.TestStatus;
import com.janus.exam.user.dto.PagedResponse;
import java.util.List;
import org.springframework.data.domain.Pageable;

/**
 * Service contract for creating, configuring, scheduling, publishing, and closing examinations.
 */
public interface TestService {

    TestDetailResponse createTest(Long currentUserId, CreateTestRequest request);

    TestDetailResponse getTestById(Long testId);

    TestDetailResponse getTestById(Long testId, UserPrincipal principal);

    PagedResponse<TestSummaryResponse> listTests(String keyword, String subject, TestStatus status, Pageable pageable);

    PagedResponse<TestSummaryResponse> listTests(
            String keyword,
            String subject,
            TestStatus status,
            Pageable pageable,
            UserPrincipal principal
    );

    TestDetailResponse updateTest(Long testId, UpdateTestRequest request, UserPrincipal principal);

    void deleteDraftTest(Long testId, UserPrincipal principal);

    TestDetailResponse addSection(Long testId, TestSectionRequest request, UserPrincipal principal);

    TestDetailResponse updateSection(Long testId, Long sectionId, TestSectionRequest request, UserPrincipal principal);

    TestDetailResponse deleteSection(Long testId, Long sectionId, UserPrincipal principal);

    TestDetailResponse addQuestionsToSection(
            Long testId, Long sectionId, List<TestQuestionRequest> requests, UserPrincipal principal);

    TestDetailResponse addQuestionsByFilter(
            Long testId, Long sectionId, AddQuestionsByFilterRequest filterRequest, UserPrincipal principal);

    TestDetailResponse removeQuestionFromTest(Long testId, Long testQuestionId, UserPrincipal principal);

    TestDetailResponse publishTest(Long testId);

    TestDetailResponse publishTest(Long testId, UserPrincipal principal);

    TestDetailResponse closeTest(Long testId, UserPrincipal principal);
}
