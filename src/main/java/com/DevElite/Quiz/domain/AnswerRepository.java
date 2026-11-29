
package com.DevElite.Quiz.domain;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository for managing student Answer submissions.
 */
public interface AnswerRepository extends CrudRepository<Answer, Long> {

}
