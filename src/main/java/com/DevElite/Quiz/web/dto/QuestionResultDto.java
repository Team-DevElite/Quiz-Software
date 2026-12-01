
package com.DevElite.Quiz.web.dto;

/**
 * Aggregated answer statistics for one question in a quiz.
 */
public record QuestionResultDto(
        Long questionId,
        String questionText,
        String questionDifficulty,
        long totalAnswers,
        long correctAnswers,
        long wrongAnswers
) {
}
