package com.janus.exam.analytics;

import com.janus.exam.model.ExamResult;
import com.janus.exam.model.Question;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsService {
    public Map<String, List<Question>> questionsByTag(List<Question> questions) {
        return questions.stream().collect(Collectors.groupingBy(
                Question::tag, java.util.TreeMap::new, Collectors.toList()));
    }

    public List<ExamResult> topperList(List<ExamResult> results, int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("Limit must be positive.");
        }
        return results.stream()
                .sorted(Comparator.comparingDouble(ExamResult::percentage).reversed()
                        .thenComparingLong(ExamResult::studentId))
                .limit(limit)
                .toList();
    }

    public Map<Integer, Double> difficultyIndexByLevel(List<QuestionStatistics> statistics,
                                                        List<Question> questions) {
        Map<Long, Double> indexByQuestion = statistics.stream().collect(Collectors.toMap(
                QuestionStatistics::questionId, QuestionStatistics::difficultyIndex));
        return questions.stream().collect(Collectors.groupingBy(
                Question::difficulty,
                java.util.TreeMap::new,
                Collectors.averagingDouble(question -> indexByQuestion.getOrDefault(question.id(), 0.0))));
    }
}
