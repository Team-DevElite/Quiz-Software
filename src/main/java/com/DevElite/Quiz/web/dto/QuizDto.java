package com.DevElite.Quiz.web.dto;

import java.time.LocalDate;

public record QuizDto(
        Long id,
        String name,
        String description,
        String courseCode,
        LocalDate createdAt
) {
}