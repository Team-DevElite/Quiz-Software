package com.DevElite.Quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import java.time.LocalDateTime;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;
import com.DevElite.Quiz.domain.Review;
import com.DevElite.Quiz.domain.ReviewRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReviewRestControllerTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private QuizRepository quizRepository;
    @Autowired private ReviewRepository reviewRepository;
    @Autowired private EntityManager entityManager;

    private Quiz createQuiz(boolean published) {
        return quizRepository.save(new Quiz("Review Quiz", "Testing", "TEST101", published));
    }

    private void postReview(Long quizId, String body, int expectedStatus) throws Exception {
        mockMvc.perform(post("/api/quizzes/" + quizId + "/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    void documentsReviewListResponseAndServesSwaggerUi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews'].get.responses['200'].content['application/json'].schema.type")
                        .value("array"));
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void listsOnlyRequestedQuizReviewsNewestFirst() throws Exception {
        Quiz quiz = createQuiz(true);
        LocalDateTime timestamp = LocalDateTime.of(2026, 12, 4, 12, 0);
        Review older = new Review(quiz, "First student", 2, "Needs more examples");
        older.setCreatedAt(timestamp.minusDays(1));
        reviewRepository.save(older);
        Review tied = new Review(quiz, "Second student", 4, "Useful practice");
        tied.setCreatedAt(timestamp);
        reviewRepository.save(tied);
        Review newest = new Review(quiz, "Latest student", 5, "Very helpful");
        newest.setCreatedAt(timestamp);
        reviewRepository.save(newest);
        reviewRepository.save(new Review(createQuiz(true), "Other quiz", 1, "Unrelated"));

        mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(newest.getId().intValue()))
                .andExpect(jsonPath("$[0].quizId").value(quiz.getId().intValue()))
                .andExpect(jsonPath("$[0].nickname").value("Latest student"))
                .andExpect(jsonPath("$[0].rating").value(5))
                .andExpect(jsonPath("$[0].comment").value("Very helpful"))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andExpect(jsonPath("$[1].id").value(tied.getId().intValue()))
                .andExpect(jsonPath("$[2].id").value(older.getId().intValue()));
    }

    @Test
    void publishedQuizWithoutReviewsReturnsEmptyArray() throws Exception {
        mockMvc.perform(get("/api/quizzes/" + createQuiz(true).getId() + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void reviewsOfMissingOrUnpublishedQuizAreNotVisible() throws Exception {
        Quiz draft = createQuiz(false);
        reviewRepository.save(new Review(draft, "Student", 3, "Hidden review"));
        mockMvc.perform(get("/api/quizzes/" + draft.getId() + "/reviews"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/quizzes/999999/reviews"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/quizzes/abc/reviews"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createsReviewForPublishedQuiz() throws Exception {
        Quiz quiz = createQuiz(true);

        mockMvc.perform(post("/api/quizzes/" + quiz.getId() + "/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nickname\":\"quizlover9000\",\"rating\":4,\"comment\":\"  Great quiz!  \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.quizId").value(quiz.getId().intValue()))
                .andExpect(jsonPath("$.nickname").value("quizlover9000"))
                .andExpect(jsonPath("$.rating").value(4))
                .andExpect(jsonPath("$.comment").value("Great quiz!"))
                .andExpect(jsonPath("$.createdAt").exists());

        assertEquals(1, reviewRepository.findByQuizId(quiz.getId()).size());
    }

    @Test
    void allowsMultipleReviewsForSameQuiz() throws Exception {
        Quiz quiz = createQuiz(true);

        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":5,\"comment\":\"Loved it\"}", 201);
        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":2,\"comment\":\"Too hard\"}", 201);

        assertEquals(2, reviewRepository.findByQuizId(quiz.getId()).size());
    }

    @Test
    void rejectsInvalidRatings() throws Exception {
        Quiz quiz = createQuiz(true);

        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":0,\"comment\":\"Bad\"}", 400);
        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":6,\"comment\":\"Bad\"}", 400);
        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"comment\":\"No rating\"}", 400);

        assertEquals(0L, reviewRepository.count());
    }

    @Test
    void rejectsBlankOrMissingOrTooLongComment() throws Exception {
        Quiz quiz = createQuiz(true);

        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":3,\"comment\":\"   \"}", 400);
        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":3}", 400);
        postReview(quiz.getId(),
                "{\"nickname\":\"quizlover9000\",\"rating\":3,\"comment\":\"" + "x".repeat(1001) + "\"}", 400);

        assertEquals(0L, reviewRepository.count());
    }

    @Test
    void rejectsBlankMissingOrTooLongNickname() throws Exception {
        Quiz quiz = createQuiz(true);

        postReview(quiz.getId(), "{\"nickname\":\"  \",\"rating\":3,\"comment\":\"Hi\"}", 400);
        postReview(quiz.getId(), "{\"rating\":3,\"comment\":\"Hi\"}", 400);
        postReview(quiz.getId(),
                "{\"nickname\":\"" + "n".repeat(51) + "\",\"rating\":3,\"comment\":\"Hi\"}", 400);

        assertEquals(0L, reviewRepository.count());
    }

    @Test
    void missingQuizReturnsNotFound() throws Exception {
        postReview(999999L, "{\"nickname\":\"quizlover9000\",\"rating\":3,\"comment\":\"Hello\"}", 404);
        assertEquals(0L, reviewRepository.count());
    }

    @Test
    void unpublishedQuizReturnsNotFound() throws Exception {
        Quiz quiz = createQuiz(false);

        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":3,\"comment\":\"Hello\"}", 404);
        assertEquals(0L, reviewRepository.count());
    }

    @Test
    void invalidQuizIdReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/quizzes/abc/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nickname\":\"quizlover9000\",\"rating\":3,\"comment\":\"Hello\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deletingQuizRemovesItsReviews() throws Exception {
        Quiz quiz = createQuiz(true);
        reviewRepository.save(new Review(quiz, "quizlover9000", 5, "Nice"));

        entityManager.flush();
        entityManager.clear();
        quizRepository.deleteById(quiz.getId());
        entityManager.flush();

        assertEquals(0L, reviewRepository.count());
    }
}