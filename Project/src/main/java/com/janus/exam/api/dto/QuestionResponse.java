package com.janus.exam.api.dto;

import java.util.List;

public record QuestionResponse(
        long id,
        String prompt,
        List<String> options,
        int marks
) {
}
