
package com.DevElite.Quiz.web;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.DevElite.Quiz.domain.Answer;
import com.DevElite.Quiz.domain.AnswerRepository;
import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.QuestionRepository;
import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.service.QuizService;
import com.DevElite.Quiz.web.dto.AnswerOptionDto;
import com.DevElite.Quiz.web.dto.QuestionDto;
import com.DevElite.Quiz.web.dto.QuestionResultDto;
import com.DevElite.Quiz.web.dto.QuizDto;
import com.DevElite.Quiz.web.dto.SpringErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/quizzes")
@Tag(name = "Quizzes", description = "Browse published quizzes, their questions and aggregate results")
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
    @Operation(summary = "List published quizzes",
            description = "Returns all published quizzes, or an empty list when no quizzes are published.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Published quizzes retrieved successfully",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = Quiz.class))))
    })
    public Iterable<Quiz> getQuizzes() {
        return quizService.getPublishedQuizzes();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a published quiz by ID",
            description = "Returns the published quiz's ID, name, description, course code, creation date and category (null when uncategorized). "
                    + "Missing and unpublished quizzes both return 404.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Published quiz retrieved successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = QuizDto.class))),
        @ApiResponse(responseCode = "400", description = "Quiz ID is not a valid integer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quiz does not exist or is not published",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public QuizDto getQuiz(@PathVariable Long id) {
        Quiz quiz = getPublishedQuiz(id);

        return new QuizDto(
                quiz.getId(),
                quiz.getName(),
                quiz.getDescription(),
                quiz.getCourseCode(),
                quiz.getCreatedAt(),
                // Uncategorized quizzes expose a null category.
                quiz.getCategory() == null ? null : new QuizDto.CategorySummaryDto(
                        quiz.getCategory().getId(),
                        quiz.getCategory().getName(),
                        quiz.getCategory().getDescription())
        );
    }

    @GetMapping("/{id}/questions")
    @Operation(summary = "List questions for a published quiz",
            description = "Returns questions with answer option IDs and text, ordered by difficulty: "
                    + "Easy, Normal, Hard, then other values. Correctness is not included. "
                    + "Returns an empty list when the published quiz has no questions.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Quiz questions retrieved successfully",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = QuestionDto.class)))),
        @ApiResponse(responseCode = "400", description = "Quiz ID is not a valid integer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quiz does not exist or is not published",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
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
    @Operation(summary = "Get results for a published quiz",
            description = "Returns per-question total, correct and wrong submission counts, ordered by difficulty. "
                    + "Unanswered questions have zero counts; quizzes without questions return an empty array. "
                    + "Missing and unpublished quizzes both return 404.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Quiz results retrieved successfully",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = QuestionResultDto.class)))),
        @ApiResponse(responseCode = "400", description = "Quiz ID is not a valid integer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quiz does not exist or is not published",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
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
