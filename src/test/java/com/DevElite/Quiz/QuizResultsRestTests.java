
package com.DevElite.Quiz;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.DevElite.Quiz.domain.Answer;
import com.DevElite.Quiz.domain.AnswerOption;
import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.AnswerRepository;
import com.DevElite.Quiz.domain.Question;
import com.DevElite.Quiz.domain.QuestionRepository;
import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class QuizResultsRestTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Test
    void returnsCorrectAndWrongCountsIncludingQuestionsWithoutAnswers()
            throws Exception {

        Quiz quiz = quizRepository.save(
                new Quiz("Results Test", "Testing results", "RES101", true));

        Question first = questionRepository.save(
                new Question("First question?", "Easy", quiz));

        Question second = questionRepository.save(
                new Question("Second question?", "Hard", quiz));

        AnswerOption correct = answerOptionRepository.save(
                new AnswerOption("Correct", true, first));

        AnswerOption wrong = answerOptionRepository.save(
                new AnswerOption("Wrong", false, first));

        answerRepository.save(new Answer(correct));
        answerRepository.save(new Answer(correct));
        answerRepository.save(new Answer(wrong));

        mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/results"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].questionId")
                        .value(first.getId().intValue()))
                .andExpect(jsonPath("$[0].questionText")
                        .value("First question?"))
                .andExpect(jsonPath("$[0].questionDifficulty")
                        .value("Easy"))
                .andExpect(jsonPath("$[0].totalAnswers").value(3))
                .andExpect(jsonPath("$[0].correctAnswers").value(2))
                .andExpect(jsonPath("$[0].wrongAnswers").value(1))
                .andExpect(jsonPath("$[1].questionId")
                        .value(second.getId().intValue()))
                .andExpect(jsonPath("$[1].totalAnswers").value(0))
                .andExpect(jsonPath("$[1].correctAnswers").value(0))
                .andExpect(jsonPath("$[1].wrongAnswers").value(0));
    }

    @Test
    void missingQuizReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/quizzes/999999999/results"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unpublishedQuizReturnsNotFound() throws Exception {
        Quiz quiz = quizRepository.save(
                new Quiz("Draft Results", "Not public", "RES102", false));

        mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/results"))
                .andExpect(status().isNotFound());
    }
}
