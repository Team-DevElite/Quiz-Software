package com.DevElite.Quiz.web.dto;

import java.time.LocalDateTime;

/** Response returned by {@code POST /api/quizzes/{quizId}/reviews}. */
public record ReviewResponseDto(
        Long id,
        Long quizId,
        String nickname,
        int rating,
        String comment,
        LocalDateTime createdAt
) {
}