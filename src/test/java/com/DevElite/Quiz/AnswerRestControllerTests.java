
package com.DevElite.Quiz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.DevElite.Quiz.domain.AnswerOption;
import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.AnswerRepository;
import com.DevElite.Quiz.domain.Question;
import com.DevElite.Quiz.domain.QuestionRepository;
import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;

@SpringBootTest
@AutoConfigureMockMvc
class AnswerRestControllerTests extends IsolatedDatabaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    private AnswerOption createAnswerOption(
            boolean published, boolean correct) {

        Quiz quiz = quizRepository.save(
                new Quiz("Answer Test Quiz", "Testing", "TEST101", published));

        Question question = questionRepository.save(
                new Question("Test question?", "Easy", quiz));

        return answerOptionRepository.save(
                new AnswerOption("Test answer", correct, question));
    }

    @Test
    void createAnswerSavesAnswerForPublishedQuiz() throws Exception {

        AnswerOption option = createAnswerOption(true, true);

        var response = mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":" + option.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.answerOptionId")
                        .value(option.getId().intValue()))
                .andExpect(jsonPath("$.questionId")
                        .value(option.getQuestion().getId().intValue()))
                .andExpect(jsonPath("$.isCorrect").value(true))
                .andExpect(jsonPath("$.correctAnswerOptionId")
                        .value(option.getId().intValue()))
                .andReturn().getResponse();

        Long savedId = objectMapper.readTree(response.getContentAsString()).get("id").longValue();
        entityManager.flush();
        entityManager.clear();
        assertEquals(1L, answerRepository.count());
        var saved = answerRepository.findById(savedId).orElseThrow();
        assertEquals(option.getId(), saved.getAnswerOption().getId());
        assertEquals(option.getQuestion().getId(), saved.getAnswerOption().getQuestion().getId());
        assertNotNull(saved.getAnsweredAt());
    }

    @Test
    void submitsIncorrectAnswer() throws Exception {

        AnswerOption option = createAnswerOption(true, false);

        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":" + option.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isCorrect").value(false));

        assertEquals(1L, answerRepository.count());
    }

    @Test
    void incorrectAnswerRevealsCorrectOption() throws Exception {

        AnswerOption wrong = createAnswerOption(true, false);
        AnswerOption right = answerOptionRepository.save(
                new AnswerOption("Right answer", true, wrong.getQuestion()));

        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":" + wrong.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isCorrect").value(false))
                .andExpect(jsonPath("$.correctAnswerOptionId")
                        .value(right.getId().intValue()));
    }

    @Test
    void correctAnswerOptionIdIsNullWhenNoOptionIsCorrect() throws Exception {

        AnswerOption option = createAnswerOption(true, false);

        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":" + option.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correctAnswerOptionId").isEmpty());
    }

    @Test
    void createAnswerDoesNotSaveAnswerWithoutAnswerOption() throws Exception {

        for (String body : new String[] {"{}", "{\"answerOptionId\":null}"}) {
            mockMvc.perform(post("/api/answers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
                    .andExpect(status().isBadRequest());
        }

        assertEquals(0L, answerRepository.count());
    }

    @Test
    void createAnswerDoesNotSaveAnswerForNonExistingAnswerOption() throws Exception {

        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":999999}"))
                .andExpect(status().isNotFound());

        assertEquals(0L, answerRepository.count());
    }

    @Test
    void createAnswerDoesNotSaveAnswerForNonPublishedQuiz() throws Exception {

        AnswerOption option = createAnswerOption(false, true);

        mockMvc.perform(post("/api/answers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"answerOptionId\":" + option.getId() + "}"))
                .andExpect(status().isForbidden());

        assertEquals(0L, answerRepository.count());
    }
}