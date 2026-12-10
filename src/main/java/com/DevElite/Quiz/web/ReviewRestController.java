package com.DevElite.Quiz.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.DevElite.Quiz.service.ReviewService;
import com.DevElite.Quiz.web.dto.CreateReviewDto;
import com.DevElite.Quiz.web.dto.ReviewResponseDto;
import com.DevElite.Quiz.web.dto.SpringErrorResponse;
import com.DevElite.Quiz.web.dto.UpdateReviewDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Student REST endpoints for listing, creating, editing, and deleting quiz reviews. */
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
            description = "Saves a required nonblank nickname (max 50 characters), an integer rating from 1 to 5, "
                    + "and a required nonblank comment (max 1000 characters) for a published quiz. "
                    + "Fractional ratings return 400; nickname and comment are trimmed before saving. "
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

    /**
     * Updates an existing student review belonging to a published quiz (Issue #51).
     *
     * @param quizId identifier of the published quiz
     * @param reviewId identifier of the review to edit
     * @param request validated updated nickname, rating, and comment
     * @return updated review DTO
     */
    @PutMapping("/{reviewId}")
    @Operation(summary = "Update a quiz review",
            description = "Updates the required nonblank nickname (max 50 characters), integer rating from 1 to 5, "
                    + "and required nonblank comment (max 1000 characters) for a published quiz, preserving createdAt. "
                    + "Fractional ratings return 400; nickname and comment are trimmed before saving. "
                    + "Missing or unpublished quizzes and missing or mismatched reviews return 404.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Review updated successfully",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = ReviewResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Quiz ID or review ID is not a valid integer, or nickname/rating/comment is missing or invalid",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quiz does not exist or is not published, or review does not exist for this quiz",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public ReviewResponseDto updateReview(
            @PathVariable Long quizId,
            @PathVariable Long reviewId,
            @Valid @RequestBody UpdateReviewDto request) {
        return reviewService.updateReview(quizId, reviewId, request);
    }

    /** Deletes an existing review belonging to a published quiz. */
    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete a quiz review",
            description = "Deletes an existing review belonging to a published quiz. Missing or unpublished quizzes "
                    + "and missing or mismatched reviews return 404. Success returns 204 with no response body.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Review deleted successfully; no response body",
                content = @Content),
        @ApiResponse(responseCode = "400", description = "Quiz ID or review ID is not a valid integer",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Quiz is missing or unpublished, or review is missing or belongs to another quiz",
                content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = SpringErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long quizId,
            @PathVariable Long reviewId) {

        reviewService.deleteReview(quizId, reviewId);

        return ResponseEntity.noContent().build();
    }
}
