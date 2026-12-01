
package com.DevElite.Quiz.web;

import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.AnswerRepository;
import com.DevElite.Quiz.domain.QuestionRepository;
import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.Answer;
import com.DevElite.Quiz.service.QuizService;
import com.DevElite.Quiz.web.dto.AnswerOptionDto;
import com.DevElite.Quiz.web.dto.QuestionDto;
import com.DevElite.Quiz.web.dto.QuizDto;
import com.DevElite.Quiz.web.dto.QuestionResultDto;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/quizzes")
public class QuizRestController {

    private final QuizService quizService;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final AnswerRepository answerRepository;

    public QuizRestController(
            QuizService quizService,
            QuestionRepository questionRepository,
            AnswerOptionRepository answerOptionRepository,
            AnswerRepository answerRepository) {
        this.quizService = quizService;
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.answerRepository = answerRepository;
    }

    @GetMapping
    public Iterable<Quiz> getQuizzes() {
        return quizService.getPublishedQuizzes();
    }

    @GetMapping("/{id}")
    public QuizDto getQuiz(@PathVariable Long id) {
        Quiz quiz = getPublishedQuiz(id);

        return new QuizDto(
                quiz.getId(),
                quiz.getName(),
                quiz.getDescription(),
                quiz.getCourseCode(),
                quiz.getCreatedAt()
        );
    }

    @GetMapping("/{id}/questions")
    public List<QuestionDto> getQuizQuestions(@PathVariable Long id) {
        Quiz quiz = getPublishedQuiz(id);

        return questionRepository.findByQuizId(quiz.getId())
                .stream()
                .sorted(Comparator.comparingInt(
                        question -> difficultyOrder(question.getDifficulty())))
                .map(question -> {
                    List<AnswerOptionDto> options =
                            answerOptionRepository.findByQuestionId(question.getId())
                                    .stream()
                                    .map(option -> new AnswerOptionDto(
                                            option.getId(),
                                            option.getOptionText()))
                                    .toList();

                    return new QuestionDto(
                            question.getId(),
                            question.getQuestionText(),
                            question.getDifficulty(),
                            options
                    );
                })
                .toList();
    }

    /**
     * Return aggregated correct and incorrect submission counts for every
     * question in a published quiz, including questions with no submissions.
     */
    @GetMapping("/{id}/results")
    public List<QuestionResultDto> getQuizResults(@PathVariable Long id) {
        Quiz quiz = getPublishedQuiz(id);

        List<Answer> answers = answerRepository
                .findByAnswerOption_Question_Quiz_Id(quiz.getId());

        return questionRepository.findByQuizId(quiz.getId())
                .stream()
                .sorted(Comparator.comparingInt(
                        question -> difficultyOrder(question.getDifficulty())))
                .map(question -> {
                    List<Answer> questionAnswers = answers.stream()
                            .filter(answer -> answer.getAnswerOption()
                                    .getQuestion().getId().equals(question.getId()))
                            .toList();

                    long correctAnswers = questionAnswers.stream()
                            .filter(answer -> Boolean.TRUE.equals(
                                    answer.getAnswerOption().getIsCorrect()))
                            .count();

                    long totalAnswers = questionAnswers.size();

                    return new QuestionResultDto(
                            question.getId(),
                            question.getQuestionText(),
                            question.getDifficulty(),
                            totalAnswers,
                            correctAnswers,
                            totalAnswers - correctAnswers
                    );
                })
                .toList();
    }

    private Quiz getPublishedQuiz(Long id) {
        Quiz quiz = quizService.getQuizById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"));

        if (!Boolean.TRUE.equals(quiz.getIsPublished())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Quiz not found");
        }

        return quiz;
    }

    private int difficultyOrder(String difficulty) {
        if ("Easy".equalsIgnoreCase(difficulty)) {
            return 0;
        }
        if ("Normal".equalsIgnoreCase(difficulty)) {
            return 1;
        }
        if ("Hard".equalsIgnoreCase(difficulty)) {
            return 2;
        }
        return 3;
    }
}
