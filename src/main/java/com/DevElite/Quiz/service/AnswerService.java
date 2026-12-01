
package com.DevElite.Quiz.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.DevElite.Quiz.domain.Answer;
import com.DevElite.Quiz.domain.AnswerOption;
import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.AnswerRepository;
import com.DevElite.Quiz.web.dto.AnswerResponseDto;

@Service
@Transactional(readOnly = true)
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final AnswerOptionRepository answerOptionRepository;

    public AnswerService(
            AnswerRepository answerRepository,
            AnswerOptionRepository answerOptionRepository) {
        this.answerRepository = answerRepository;
        this.answerOptionRepository = answerOptionRepository;
    }

    @Transactional
    public AnswerResponseDto submitAnswer(Long answerOptionId) {

        if (answerOptionId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "answerOptionId is required");
        }

        AnswerOption answerOption = answerOptionRepository
                .findById(answerOptionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Answer option not found"));

        if (!Boolean.TRUE.equals(
                answerOption.getQuestion().getQuiz().getIsPublished())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot submit answers for an unpublished quiz");
        }

        Answer answer = new Answer(answerOption);

        Answer savedAnswer = answerRepository.save(answer);

        Long questionId = answerOption.getQuestion().getId();

        // Reveal the correct option after submission so students can learn from mistakes.
        // Looked up via the repository so options saved in the same transaction are found.
        Long correctAnswerOptionId = answerOptionRepository
                .findByQuestionId(questionId)
                .stream()
                .filter(option -> Boolean.TRUE.equals(option.getIsCorrect()))
                .map(AnswerOption::getId)
                .findFirst()
                .orElse(null);

        return new AnswerResponseDto(
                savedAnswer.getId(),
                answerOption.getId(),
                questionId,
                Boolean.TRUE.equals(answerOption.getIsCorrect()),
                correctAnswerOptionId
        );
    }
}
