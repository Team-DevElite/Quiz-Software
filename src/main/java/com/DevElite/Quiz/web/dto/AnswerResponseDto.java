
package com.DevElite.Quiz.web.dto;

public record AnswerResponseDto(
        Long id,
        Long answerOptionId,
        Long questionId,
        boolean isCorrect
) {
}
