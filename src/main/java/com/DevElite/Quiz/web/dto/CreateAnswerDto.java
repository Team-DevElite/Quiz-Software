
package com.DevElite.Quiz.web.dto;

import jakarta.validation.constraints.NotNull;

public record CreateAnswerDto(
        @NotNull(message = "answerOptionId is required")
        Long answerOptionId
) {
}
