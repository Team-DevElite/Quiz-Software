package com.DevElite.Quiz;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import com.DevElite.Quiz.domain.AnswerRepository;
import com.DevElite.Quiz.domain.CategoryRepository;
import com.DevElite.Quiz.domain.QuizRepository;
import com.DevElite.Quiz.domain.ReviewRepository;

/** Verifies the effective connection and clean starting state used by integration tests. */
@SpringBootTest
class TestDatabaseIsolationTests extends IsolatedDatabaseTest {

    @Autowired private DataSource dataSource;
    @Autowired private Environment environment;
    @Autowired private QuizRepository quizzes;
    @Autowired private CategoryRepository categories;
    @Autowired private AnswerRepository answers;
    @Autowired private ReviewRepository reviews;

    @Test
    void testsUseOnlyInMemoryH2AndStartWithoutSeedData() throws Exception {
        assertArrayEquals(new String[] {"test"}, environment.getActiveProfiles());
        assertEquals("create-drop", environment.getProperty("spring.jpa.hibernate.ddl-auto"));
        try (var connection = dataSource.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:quizzer-test"));
            assertEquals("H2", connection.getMetaData().getDatabaseProductName());
        }
        assertEquals(0L, quizzes.count());
        assertEquals(0L, categories.count());
        assertEquals(0L, answers.count());
        assertEquals(0L, reviews.count());
    }
}
