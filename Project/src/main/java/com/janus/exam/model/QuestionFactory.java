package com.janus.exam.model;

import java.util.List;
import java.util.Set;

public final class QuestionFactory {
    private QuestionFactory() {
    }

    public static Question create(QuestionType type, long id, String prompt,
                                  List<String> options, Set<String> answers,
                                  String tag, int marks, int difficulty) {
        return switch (type) {
            case MCQ -> new McqQuestion(id, prompt, options, answers, tag, marks, difficulty);
            case MULTI_SELECT -> new MultiSelectQuestion(id, prompt, options, answers, tag, marks, difficulty);
            case TRUE_FALSE -> new TrueFalseQuestion(id, prompt, options, answers, tag, marks, difficulty);
        };
    }
}
