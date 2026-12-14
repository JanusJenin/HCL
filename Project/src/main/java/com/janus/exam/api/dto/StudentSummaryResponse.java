package com.janus.exam.api.dto;

public record StudentSummaryResponse(
        long id,
        String title,
        String batch,
        int maximumMarks,
        int durationMinutes
) {
}
