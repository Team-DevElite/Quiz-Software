package com.DevElite.Quiz.web.dto;

/**
 * Response returned by {@code POST /api/answers} after a student submits an answer.
 *
 * @param id                    ID of the persisted answer
 * @param answerOptionId        ID of the option the student selected
 * @param questionId            ID of the question that was answered
 * @param isCorrect             whether the selected option is correct
 * @param correctAnswerOptionId ID of the question's correct option, so the student
 *                              dashboard can reveal it after an incorrect answer;
 *                              {@code null} when the teacher has not marked any option correct
 */
public record AnswerResponseDto(
        Long id,
        Long answerOptionId,
        Long questionId,
        boolean isCorrect,
        Long correctAnswerOptionId
) {
}
