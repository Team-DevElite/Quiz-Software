package com.DevElite.Quiz;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.AnswerRepository;
import com.DevElite.Quiz.domain.CategoryRepository;
import com.DevElite.Quiz.domain.QuestionRepository;
import com.DevElite.Quiz.domain.QuizRepository;
import com.DevElite.Quiz.domain.ReviewRepository;

import jakarta.persistence.EntityManager;

/** Pins every database test to H2 and rolls each test back after a clean start. */
@ActiveProfiles("test")
@ContextConfiguration(initializers = IsolatedDatabaseTest.DatabaseGuard.class)
@Transactional
abstract class IsolatedDatabaseTest {

    private static final Properties TEST_PROPERTIES = loadTestProperties();

    @Autowired private ReviewRepository isolationReviews;
    @Autowired private AnswerRepository isolationAnswers;
    @Autowired private AnswerOptionRepository isolationOptions;
    @Autowired private QuestionRepository isolationQuestions;
    @Autowired private QuizRepository isolationQuizzes;
    @Autowired private CategoryRepository isolationCategories;
    @Autowired private EntityManager isolationEntityManager;

    private static Properties loadTestProperties() {
        try {
            Properties properties = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"));
            if (!properties.getProperty("spring.datasource.url", "").startsWith("jdbc:h2:mem:quizzer-test;")) {
                throw new IllegalStateException("Dedicated in-memory test configuration is required");
            }
            return properties;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /** Dynamic test properties override runtime environment and system properties. */
    @DynamicPropertySource
    static void isolatedDatabaseProperties(DynamicPropertyRegistry registry) {
        TEST_PROPERTIES.stringPropertyNames().forEach(name ->
                registry.add(name, () -> TEST_PROPERTIES.getProperty(name)));
    }

    /** Refuses unexpected profiles or datasource settings before any beans can connect. */
    public static class DatabaseGuard implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext context) {
            var environment = context.getEnvironment();
            if (!Arrays.equals(new String[] {"test"}, environment.getActiveProfiles())
                    || !TEST_PROPERTIES.getProperty("spring.datasource.url").equals(
                            environment.getProperty("spring.datasource.url"))
                    || !"org.h2.Driver".equals(environment.getProperty("spring.datasource.driver-class-name"))) {
                throw new IllegalStateException("Database tests require only the isolated H2 test configuration");
            }
        }
    }

    /** Removes startup seeds in FK order inside the transaction that Spring rolls back. */
    @BeforeEach
    void startWithEmptyDatabase() {
        isolationReviews.deleteAll();
        isolationAnswers.deleteAll();
        isolationEntityManager.flush();
        isolationOptions.deleteAll();
        isolationEntityManager.flush();
        isolationQuestions.deleteAll();
        isolationEntityManager.flush();
        isolationQuizzes.deleteAll();
        isolationEntityManager.flush();
        isolationCategories.deleteAll();
        isolationEntityManager.flush();
        isolationEntityManager.clear();
    }
}
