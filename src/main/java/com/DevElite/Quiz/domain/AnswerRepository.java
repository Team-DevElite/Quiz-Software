
package com.DevElite.Quiz.domain;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository for managing student Answer submissions.
 */
public interface AnswerRepository extends CrudRepository<Answer, Long> {

    /**
     * Retrieve all submitted answers belonging to a quiz.
     */
    List<Answer> findByAnswerOption_Question_Quiz_Id(Long quizId);

}
