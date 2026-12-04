package com.DevElite.Quiz.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.DevElite.Quiz.service.ReviewService;
import com.DevElite.Quiz.web.dto.CreateReviewDto;
import com.DevElite.Quiz.web.dto.ReviewResponseDto;
import com.DevElite.Quiz.web.dto.SpringErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Student REST endpoint for reviewing a quiz. */
@RestController
@RequestMapping("/api/quizzes/{quizId}/reviews")
@CrossOrigin(origins = "*")
@Tag(name = "Reviews", description = "Review published quizzes")
public class ReviewRestController {

    private final ReviewService reviewService;

    public ReviewRestController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** Lists reviews without exposing the quiz entity or its relationships. */
    @GetMapping
    @Operation(summary = "View quiz reviews", description = "Returns reviews newest first for a published quiz.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reviews, or an empty array when there are none",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = ReviewResponseDto.class)))),
        @ApiResponse(responseCode = "400", description = "Quiz ID is not a valid integer",
                content = @Content(schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quiz does not exist or is not published",
                content = @Content(schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public List<ReviewResponseDto> getReviews(@PathVariable Long quizId) {
        return reviewService.getReviews(quizId);
    }

    @PostMapping
    @Operation(summary = "Review a quiz",
            description = "Saves a nickname, a 1-5 rating and a written comment for a published quiz. "
                    + "Missing and unpublished quizzes both return 404.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Review saved successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReviewResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Quiz ID is not a valid integer, or nickname/rating/comment is missing or invalid",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quiz does not exist or is not published",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public ResponseEntity<ReviewResponseDto> createReview(
            @PathVariable Long quizId,
            @Valid @RequestBody CreateReviewDto request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reviewService.createReview(quizId, request));
    }
}