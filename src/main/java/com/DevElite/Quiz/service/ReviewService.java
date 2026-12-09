package com.DevElite.Quiz.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;
import com.DevElite.Quiz.domain.Review;
import com.DevElite.Quiz.domain.ReviewRepository;
import com.DevElite.Quiz.web.dto.CreateReviewDto;
import com.DevElite.Quiz.web.dto.ReviewResponseDto;
import com.DevElite.Quiz.web.dto.UpdateReviewDto;

/** Business logic for student quiz reviews. */
@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final QuizRepository quizRepository;

    public ReviewService(ReviewRepository reviewRepository, QuizRepository quizRepository) {
        this.reviewRepository = reviewRepository;
        this.quizRepository = quizRepository;
    }

    /** Returns reviews of a published quiz; missing and unpublished quizzes return 404. */
    public List<ReviewResponseDto> getReviews(Long quizId) {
        quizRepository.findById(quizId)
                .filter(quiz -> Boolean.TRUE.equals(quiz.getIsPublished()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));

        return reviewRepository.findByQuizIdOrderByCreatedAtDescIdDesc(quizId).stream()
                .map(review -> new ReviewResponseDto(review.getId(), quizId, review.getNickname(),
                        review.getRating(), review.getComment(), review.getCreatedAt()))
                .toList();
    }

    /** Saves a review; 404 when the quiz is missing or unpublished. */
    @Transactional
    public ReviewResponseDto createReview(Long quizId, CreateReviewDto request) {
        Quiz quiz = quizRepository.findById(quizId)
                .filter(found -> Boolean.TRUE.equals(found.getIsPublished()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"));

        Review saved = reviewRepository.save(
                new Review(quiz, request.nickname().trim(), request.rating(), request.comment().trim()));

        return new ReviewResponseDto(
                saved.getId(),
                quiz.getId(),
                saved.getNickname(),
                saved.getRating(),
                saved.getComment(),
                saved.getCreatedAt());
    }

    /**
     * Updates an existing review belonging to a published quiz while preserving its original creation timestamp.
     *
     * @param quizId identifier of the published quiz owning the review
     * @param reviewId identifier of the review to update
     * @param request validated replacement nickname, 1-5 rating, and comment
     * @return updated review DTO
     * @throws ResponseStatusException 404 when the quiz is missing/unpublished or the review does not belong to it
     */
    @Transactional
    public ReviewResponseDto updateReview(Long quizId, Long reviewId, UpdateReviewDto request) {
        Quiz quiz = quizRepository.findById(quizId)
                .filter(found -> Boolean.TRUE.equals(found.getIsPublished()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"));

        Review review = reviewRepository.findByIdAndQuizId(reviewId, quiz.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        review.setNickname(request.nickname().trim());
        review.setRating(request.rating());
        review.setComment(request.comment().trim());

        Review saved = reviewRepository.save(review);

        return new ReviewResponseDto(
                saved.getId(),
                quiz.getId(),
                saved.getNickname(),
                saved.getRating(),
                saved.getComment(),
                saved.getCreatedAt());
    }
    @Transactional
    public void deleteReview(Long quizId, Long reviewId) {
        Quiz quiz = quizRepository.findById(quizId)
                .filter(found -> Boolean.TRUE.equals(found.getIsPublished()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Quiz not found"));

        Review review = reviewRepository.findByIdAndQuizId(reviewId, quiz.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        reviewRepository.delete(review);
           }
}