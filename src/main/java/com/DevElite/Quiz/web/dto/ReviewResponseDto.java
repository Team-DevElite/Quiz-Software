package com.DevElite.Quiz.web.dto;

import java.time.LocalDateTime;

/** Response returned by {@code GET}, {@code POST}, and {@code PUT} endpoints under {@code /api/quizzes/{quizId}/reviews}. */
public record ReviewResponseDto(
        Long id,
        Long quizId,
        String nickname,
        int rating,
        String comment,
        LocalDateTime createdAt
) {
}