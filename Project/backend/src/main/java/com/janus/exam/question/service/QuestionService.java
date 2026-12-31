package com.janus.exam.question.service;

import com.janus.exam.question.dto.CsvImportSummaryResponse;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.dto.QuestionResponse;
import com.janus.exam.question.dto.StudentQuestionResponse;
import com.janus.exam.question.dto.UpdateQuestionTagsRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.user.dto.PagedResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service contract for managing question bank items, tags, filtering, and CSV imports.
 */
public interface QuestionService {

    QuestionResponse createQuestion(Long currentUserId, QuestionRequest request);

    QuestionResponse getQuestionById(Long questionId);

    PagedResponse<QuestionResponse> searchQuestions(
            String keyword,
            QuestionType questionType,
            DifficultyLevel difficulty,
            String subject,
            String tag,
            Boolean activeOnly,
            Pageable pageable
    );

    PagedResponse<QuestionResponse> getQuestionsByTag(String tagName, Pageable pageable);

    QuestionResponse updateQuestion(Long questionId, QuestionRequest request, UserPrincipal principal);

    void deleteQuestion(Long questionId, UserPrincipal principal);

    QuestionResponse updateQuestionTags(Long questionId, UpdateQuestionTagsRequest request, UserPrincipal principal);

    CsvImportSummaryResponse importQuestionsFromCsv(Long currentUserId, MultipartFile file);

    /**
     * Maps a QuestionEntity to a student-safe DTO without correct answers or explanations (NFR-P4).
     */
    StudentQuestionResponse toStudentSafeView(QuestionEntity entity);
}
