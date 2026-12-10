package com.DevElite.Quiz.web.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Request body of {@code POST /api/quizzes/{quizId}/reviews}. */
public record CreateReviewDto(
        @NotBlank(message = "nickname is required")
        @Size(max = 50, message = "nickname must be at most 50 characters")
        String nickname,

        @NotNull(message = "rating is required")
        @JsonDeserialize(using = ReviewRatingDeserializer.class)
        @Min(value = 1, message = "rating must be between 1 and 5")
        @Max(value = 5, message = "rating must be between 1 and 5")
        Integer rating,

        @NotBlank(message = "comment is required")
        @Size(max = 1000, message = "comment must be at most 1000 characters")
        String comment
) {
}
