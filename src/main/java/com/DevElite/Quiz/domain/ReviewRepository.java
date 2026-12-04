package com.DevElite.Quiz.domain;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

/** Repository for persisting student {@link Review}s of quizzes. */
public interface ReviewRepository extends CrudRepository<Review, Long> {

    /** Returns newest reviews first, breaking timestamp ties by ID. */
    List<Review> findByQuizIdOrderByCreatedAtDescIdDesc(Long quizId);

    List<Review> findByQuizId(Long quizId);
}