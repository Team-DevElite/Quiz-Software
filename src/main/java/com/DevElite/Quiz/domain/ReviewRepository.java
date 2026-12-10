package com.DevElite.Quiz.domain;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

/** Repository for persisting student {@link Review}s of quizzes. */
public interface ReviewRepository extends CrudRepository<Review, Long> {

    /** Returns newest reviews first, breaking timestamp ties by ID. */
    List<Review> findByQuizIdOrderByCreatedAtDescIdDesc(Long quizId);

    List<Review> findByQuizId(Long quizId);

    /**
     * Finds a review by its ID only if it belongs to the specified quiz.
     *
     * @param id review identifier
     * @param quizId owning quiz identifier
     * @return matching review, or empty if absent or owned by a different quiz
     */
    Optional<Review> findByIdAndQuizId(Long id, Long quizId);
}