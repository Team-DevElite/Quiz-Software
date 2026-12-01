
package com.DevElite.Quiz.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.DevElite.Quiz.service.AnswerService;
import com.DevElite.Quiz.web.dto.AnswerResponseDto;
import com.DevElite.Quiz.web.dto.CreateAnswerDto;
import com.DevElite.Quiz.web.dto.SpringErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/answers")
@CrossOrigin(origins = "*")
@Tag(name = "Answers", description = "Submit answers to published quizzes")
public class AnswerRestController {

    private final AnswerService answerService;

    public AnswerRestController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PostMapping
    @Operation(summary = "Submit an answer",
            description = "Saves an answer using the required answerOptionId for a published quiz. "
                    + "Returns the saved answer ID, answer option ID, question ID, whether the answer is correct, and the ID of the correct option (null if none is marked correct).")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Answer saved successfully with correctness feedback",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = AnswerResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Request body is missing or malformed, or answerOptionId is missing or invalid",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "The answer option belongs to an unpublished quiz",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Answer option does not exist",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public ResponseEntity<AnswerResponseDto> submitAnswer(
            @Valid @RequestBody CreateAnswerDto request) {

        AnswerResponseDto response =
                answerService.submitAnswer(request.answerOptionId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
