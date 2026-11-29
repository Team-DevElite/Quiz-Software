package com.DevElite.Quiz.web.dto;

import java.util.List;

public record QuestionDto(
        Long id,
        String questionText,
        String difficulty,
        List<AnswerOptionDto> answerOptions
) {
}