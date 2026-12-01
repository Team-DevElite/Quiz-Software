package com.DevElite.Quiz.web.dto;

import java.time.LocalDate;

/**
 * Published quiz details returned by {@code GET /api/quizzes/{id}}.
 *
 * @param category the quiz's category, or {@code null} when the quiz is uncategorized
 */
public record QuizDto(
        Long id,
        String name,
        String description,
        String courseCode,
        LocalDate createdAt,
        CategorySummaryDto category
) {

    /**
     * Flat category view embedded in quiz details (no quiz list, so no JSON recursion).
     *
     * @param id          category ID
     * @param name        category name
     * @param description optional category description
     */
    public record CategorySummaryDto(Long id, String name, String description) {
    }
}
