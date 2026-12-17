package com.janus.exam.result.service;

import com.janus.exam.result.analytics.ResultReport;
import com.janus.exam.result.dto.CsvExportFile;
import com.janus.exam.result.dto.QuestionDifficultyDto;
import com.janus.exam.result.dto.SectionAnalyticsDto;
import com.janus.exam.result.dto.TopperEntryDto;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.user.dto.PagedResponse;
import java.util.List;
import org.springframework.data.domain.Pageable;

/**
 * Service contract for test analytics, difficulty index calculations, and CSV report exports.
 */
public interface AnalyticsService {

    ResultReport getTestAnalytics(Long testId, UserPrincipal principal);

    PagedResponse<TopperEntryDto> getToppers(Long testId, Pageable pageable, UserPrincipal principal);

    List<SectionAnalyticsDto> getSectionAnalytics(Long testId, UserPrincipal principal);

    List<QuestionDifficultyDto> getQuestionDifficultyAnalytics(Long testId, UserPrincipal principal);

    CsvExportFile exportResultsCsv(Long testId, UserPrincipal principal);

    CsvExportFile exportToppersCsv(Long testId, UserPrincipal principal);

    CsvExportFile exportQuestionsCsv(Long testId, UserPrincipal principal);

    CsvExportFile exportSectionsCsv(Long testId, UserPrincipal principal);
}
