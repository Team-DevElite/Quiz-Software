package com.DevElite.Quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import java.time.LocalDateTime;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;
import com.DevElite.Quiz.domain.Review;
import com.DevElite.Quiz.domain.ReviewRepository;

import jakarta.persistence.EntityManager;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class ReviewRestControllerTests extends IsolatedDatabaseTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private QuizRepository quizRepository;
    @Autowired private ReviewRepository reviewRepository;
    @Autowired private EntityManager entityManager;
    @Autowired private ObjectMapper objectMapper;

    private Quiz createQuiz(boolean published) {
        return quizRepository.save(new Quiz("Review Quiz", "Testing", "TEST101", published));
    }

    private void postReview(Long quizId, String body, int expectedStatus) throws Exception {
        mockMvc.perform(post("/api/quizzes/" + quizId + "/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().is(expectedStatus));
    }

    private void putReview(Long quizId, Long reviewId, String body, int expectedStatus) throws Exception {
        mockMvc.perform(put("/api/quizzes/" + quizId + "/reviews/" + reviewId)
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
        postReview(quiz.getId(), "{\"nickname\":\"quizlover9000\",\"rating\":null,\"comment\":\"Null rating\"}", 400);

        assertEquals(0L, reviewRepository.count());
    }

    @Test
    void creatingReviewWithFractionalRatingReturnsBadRequestWithoutSaving() throws Exception {
        Quiz quiz = createQuiz(true);
        long originalCount = reviewRepository.count();

        for (String rating : new String[] {"4.7", "1.5", "5.9", "1.0"}) {
            postReview(quiz.getId(),
                    "{\"nickname\":\"Student\",\"rating\":" + rating + ",\"comment\":\"Review\"}", 400);
        }

        entityManager.flush();
        entityManager.clear();
        assertEquals(originalCount, reviewRepository.count());
    }

    @Test
    void updatingReviewWithFractionalRatingReturnsBadRequestWithoutChangingReview() throws Exception {
        Quiz quiz = createQuiz(true);
        Review review = reviewRepository.save(new Review(quiz, "Original", 3, "Original comment"));
        entityManager.flush();
        entityManager.clear();
        LocalDateTime createdAt = reviewRepository.findById(review.getId()).orElseThrow().getCreatedAt();
        long originalCount = reviewRepository.count();

        for (String rating : new String[] {"4.7", "1.5", "5.9", "1.0"}) {
            putReview(quiz.getId(), review.getId(),
                    "{\"nickname\":\"Changed\",\"rating\":" + rating + ",\"comment\":\"Changed comment\"}", 400);
        }

        entityManager.flush();
        entityManager.clear();
        Review unchanged = reviewRepository.findById(review.getId()).orElseThrow();
        assertEquals(originalCount, reviewRepository.count());
        assertEquals("Original", unchanged.getNickname());
        assertEquals(3, unchanged.getRating());
        assertEquals("Original comment", unchanged.getComment());
        assertEquals(createdAt, unchanged.getCreatedAt());
    }

    @Test
    void deletingExistingReviewReturnsNoContentAndRemovesItFromDatabase() throws Exception {
        Quiz quiz = createQuiz(true);
        Review review = reviewRepository.save(new Review(quiz, "Student", 3, "Delete me"));
        Review remaining = reviewRepository.save(new Review(quiz, "Other student", 5, "Keep me"));
        long originalCount = reviewRepository.count();
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(delete("/api/quizzes/{quizId}/reviews/{reviewId}", quiz.getId(), review.getId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        entityManager.flush();
        entityManager.clear();
        assertFalse(reviewRepository.existsById(review.getId()));
        assertTrue(reviewRepository.existsById(remaining.getId()));
        assertEquals(originalCount - 1, reviewRepository.count());
        mockMvc.perform(get("/api/quizzes/{quizId}/reviews", quiz.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(remaining.getId().intValue()));
    }

    @Test
    void deletingNonexistentReviewReturnsNotFoundWithoutDeletingOtherReviews() throws Exception {
        Quiz quiz = createQuiz(true);
        Review review = reviewRepository.save(new Review(quiz, "Student", 4, "Keep me"));
        long originalCount = reviewRepository.count();

        mockMvc.perform(delete("/api/quizzes/{quizId}/reviews/{reviewId}", quiz.getId(), 999999L))
                .andExpect(status().isNotFound());

        entityManager.flush();
        entityManager.clear();
        assertTrue(reviewRepository.existsById(review.getId()));
        assertEquals(originalCount, reviewRepository.count());
    }

    @Test
    void deletingReviewBelongingToAnotherQuizReturnsNotFoundWithoutDeletingIt() throws Exception {
        Quiz requestedQuiz = createQuiz(true);
        Quiz owningQuiz = createQuiz(true);
        Review review = reviewRepository.save(new Review(owningQuiz, "Student", 4, "Keep me"));
        long originalCount = reviewRepository.count();

        mockMvc.perform(delete("/api/quizzes/{quizId}/reviews/{reviewId}", requestedQuiz.getId(), review.getId()))
                .andExpect(status().isNotFound());

        entityManager.flush();
        entityManager.clear();
        assertTrue(reviewRepository.existsById(review.getId()));
        assertEquals(originalCount, reviewRepository.count());
    }

    @Test
    void deletingReviewForUnpublishedQuizReturnsNotFoundWithoutDeletingIt() throws Exception {
        Quiz draft = createQuiz(false);
        Review review = reviewRepository.save(new Review(draft, "Student", 4, "Keep me"));
        long originalCount = reviewRepository.count();

        mockMvc.perform(delete("/api/quizzes/{quizId}/reviews/{reviewId}", draft.getId(), review.getId()))
                .andExpect(status().isNotFound());

        entityManager.flush();
        entityManager.clear();
        assertTrue(reviewRepository.existsById(review.getId()));
        assertEquals(originalCount, reviewRepository.count());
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

    @Test
    void updatesExistingReviewForPublishedQuizAndPreservesCreatedAt() throws Exception {
        Quiz quiz = createQuiz(true);
        LocalDateTime originalCreatedAt = LocalDateTime.of(2026, 12, 4, 10, 30);
        Review review = new Review(quiz, "InitialName", 2, "Initial comment");
        review.setCreatedAt(originalCreatedAt);
        review = reviewRepository.save(review);

        mockMvc.perform(put("/api/quizzes/" + quiz.getId() + "/reviews/" + review.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nickname\":\"  UpdatedName  \",\"rating\":5,\"comment\":\"  Updated review text  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(review.getId().intValue()))
                .andExpect(jsonPath("$.quizId").value(quiz.getId().intValue()))
                .andExpect(jsonPath("$.nickname").value("UpdatedName"))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value("Updated review text"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-04T10:30:00"));

        entityManager.flush();
        entityManager.clear();

        assertEquals(1, reviewRepository.findByQuizId(quiz.getId()).size());
        Review reloaded = reviewRepository.findById(review.getId()).orElseThrow();
        assertEquals("UpdatedName", reloaded.getNickname());
        assertEquals(5, reloaded.getRating());
        assertEquals("Updated review text", reloaded.getComment());
        assertEquals(originalCreatedAt, reloaded.getCreatedAt());

        mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nickname").value("UpdatedName"))
                .andExpect(jsonPath("$[0].rating").value(5))
                .andExpect(jsonPath("$[0].comment").value("Updated review text"));
    }

    @Test
    void updateRejectsInvalidNicknameRatingOrComment() throws Exception {
        Quiz quiz = createQuiz(true);
        Review review = reviewRepository.save(new Review(quiz, "Original", 4, "Original comment"));

        putReview(quiz.getId(), review.getId(), "{\"nickname\":\"Valid\",\"rating\":0,\"comment\":\"Good\"}", 400);
        putReview(quiz.getId(), review.getId(), "{\"nickname\":\"Valid\",\"rating\":6,\"comment\":\"Good\"}", 400);
        putReview(quiz.getId(), review.getId(), "{\"nickname\":\"Valid\",\"comment\":\"Good\"}", 400);
        putReview(quiz.getId(), review.getId(), "{\"nickname\":\"Valid\",\"rating\":null,\"comment\":\"Good\"}", 400);
        putReview(quiz.getId(), review.getId(), "{\"nickname\":\"   \",\"rating\":3,\"comment\":\"Good\"}", 400);
        putReview(quiz.getId(), review.getId(), "{\"rating\":3,\"comment\":\"Good\"}", 400);
        putReview(quiz.getId(), review.getId(),
                "{\"nickname\":\"" + "n".repeat(51) + "\",\"rating\":3,\"comment\":\"Good\"}", 400);
        putReview(quiz.getId(), review.getId(), "{\"nickname\":\"Valid\",\"rating\":3,\"comment\":\"   \"}", 400);
        putReview(quiz.getId(), review.getId(), "{\"nickname\":\"Valid\",\"rating\":3}", 400);
        putReview(quiz.getId(), review.getId(),
                "{\"nickname\":\"Valid\",\"rating\":3,\"comment\":\"" + "x".repeat(1001) + "\"}", 400);
        putReview(quiz.getId(), review.getId(), "{bad json", 400);

        Review unchanged = reviewRepository.findById(review.getId()).orElseThrow();
        assertEquals("Original", unchanged.getNickname());
        assertEquals(4, unchanged.getRating());
        assertEquals("Original comment", unchanged.getComment());
    }

    @Test
    void updateReturnsNotFoundForMissingOrUnpublishedQuizOrMismatchedReview() throws Exception {
        Quiz publishedA = createQuiz(true);
        Quiz publishedB = createQuiz(true);
        Quiz draft = createQuiz(false);

        Review reviewOnB = reviewRepository.save(new Review(publishedB, "StudentB", 4, "On quiz B"));
        Review reviewOnDraft = reviewRepository.save(new Review(draft, "DraftStudent", 3, "On draft"));
        String validBody = "{\"nickname\":\"Edited\",\"rating\":5,\"comment\":\"Edited text\"}";

        putReview(999999L, reviewOnB.getId(), validBody, 404);
        putReview(draft.getId(), reviewOnDraft.getId(), validBody, 404);
        putReview(publishedA.getId(), 999999L, validBody, 404);
        putReview(publishedA.getId(), reviewOnB.getId(), validBody, 404);

        Review reloadedB = reviewRepository.findById(reviewOnB.getId()).orElseThrow();
        assertEquals("StudentB", reloadedB.getNickname());
        assertEquals(4, reloadedB.getRating());
        assertEquals("On quiz B", reloadedB.getComment());

        Review reloadedDraft = reviewRepository.findById(reviewOnDraft.getId()).orElseThrow();
        assertEquals("DraftStudent", reloadedDraft.getNickname());
        assertEquals(3, reloadedDraft.getRating());
        assertEquals("On draft", reloadedDraft.getComment());
    }

    @Test
    void updateReturnsBadRequestForInvalidPathIds() throws Exception {
        Quiz quiz = createQuiz(true);
        String validBody = "{\"nickname\":\"Edited\",\"rating\":5,\"comment\":\"Edited text\"}";

        mockMvc.perform(put("/api/quizzes/abc/reviews/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validBody))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/quizzes/" + quiz.getId() + "/reviews/abc")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void documentsReviewUpdateOperationInOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].put.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].put.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].put.responses['404']").exists());
    }

    @Test
    void documentsReviewDeletionWithNoContentAndActualErrorResponses() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].delete.responses.length()").value(3))
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].delete.responses['204'].content").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].delete.responses['200']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].delete.responses['400'].content['application/json'].schema['$ref']")
                        .value("#/components/schemas/SpringErrorResponse"))
                .andExpect(jsonPath("$.paths['/api/quizzes/{quizId}/reviews/{reviewId}'].delete.responses['404'].content['application/json'].schema['$ref']")
                        .value("#/components/schemas/SpringErrorResponse"));

        mockMvc.perform(delete("/api/quizzes/abc/reviews/1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/quizzes/1/reviews/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void documentsAllTwelveStudentOperationsAndValidatedReviewSchemas() throws Exception {
        var response = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk()).andReturn().getResponse();
        var document = objectMapper.readTree(response.getContentAsString());
        // Check the generated contract for all four REST controllers, including error responses.
        String[][] operations = {
                {"/api/quizzes", "get", "200"},
                {"/api/quizzes/{id}", "get", "200", "400", "404"},
                {"/api/quizzes/{id}/questions", "get", "200", "400", "404"},
                {"/api/quizzes/{id}/results", "get", "200", "400", "404"},
                {"/api/categories", "get", "200"},
                {"/api/categories/{id}", "get", "200", "400", "404"},
                {"/api/categories/{id}/quizzes", "get", "200", "400", "404"},
                {"/api/answers", "post", "201", "400", "403", "404"},
                {"/api/quizzes/{quizId}/reviews", "get", "200", "400", "404"},
                {"/api/quizzes/{quizId}/reviews", "post", "201", "400", "404"},
                {"/api/quizzes/{quizId}/reviews/{reviewId}", "put", "200", "400", "404"},
                {"/api/quizzes/{quizId}/reviews/{reviewId}", "delete", "204", "400", "404"}
        };
        int operationCount = 0;
        for (var path : document.path("paths")) {
            for (String method : new String[] {"get", "post", "put", "delete", "patch", "head", "options", "trace"}) {
                if (path.has(method)) operationCount++;
            }
        }
        assertEquals(12, operationCount);
        for (String[] expected : operations) {
            var operation = document.path("paths").path(expected[0]).path(expected[1]);
            assertFalse(operation.path("summary").asText().isBlank(), expected[0]);
            assertTrue(operation.path("tags").size() > 0, expected[0]);
            for (int index = 2; index < expected.length; index++) {
                assertTrue(operation.path("responses").has(expected[index]), expected[0] + " " + expected[index]);
            }
        }
        for (String[] request : new String[][] {
                {"/api/quizzes/{quizId}/reviews", "post", "CreateReviewDto", "201"},
                {"/api/quizzes/{quizId}/reviews/{reviewId}", "put", "UpdateReviewDto", "200"}}) {
            var operation = document.path("paths").path(request[0]).path(request[1]);
            assertTrue(operation.path("description").asText().contains("Fractional ratings return 400"));
            assertTrue(operation.path("requestBody").path("required").asBoolean());
            assertEquals("#/components/schemas/" + request[2], operation.path("requestBody")
                    .path("content").path("application/json").path("schema").path("$ref").asText());
            assertEquals("#/components/schemas/ReviewResponseDto", operation.path("responses").path(request[3])
                    .path("content").path("application/json").path("schema").path("$ref").asText());
            var schema = document.path("components").path("schemas").path(request[2]);
            assertEquals(objectMapper.readTree("[\"comment\",\"nickname\",\"rating\"]"), schema.path("required"));
            var properties = schema.path("properties");
            assertEquals("integer", properties.path("rating").path("type").asText());
            assertEquals(1, properties.path("rating").path("minimum").asInt());
            assertEquals(5, properties.path("rating").path("maximum").asInt());
            assertEquals(1, properties.path("nickname").path("minLength").asInt());
            assertEquals(50, properties.path("nickname").path("maxLength").asInt());
            assertEquals(1, properties.path("comment").path("minLength").asInt());
            assertEquals(1000, properties.path("comment").path("maxLength").asInt());
        }
    }
}
