package com.DevElite.Quiz;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.DevElite.Quiz.domain.AnswerOption;
import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.Category;
import com.DevElite.Quiz.domain.CategoryRepository;
import com.DevElite.Quiz.domain.Question;
import com.DevElite.Quiz.domain.QuestionRepository;
import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;

@SpringBootTest
@AutoConfigureMockMvc
class QuizDetailRestTests extends IsolatedDatabaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void publishedQuizDetailsAreReturned() throws Exception {
        Quiz quiz = quizRepository.save(
                new Quiz("REST Detail Test", "Test description", "TEST101", true));

        mockMvc.perform(get("/api/quizzes/" + quiz.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(quiz.getId().intValue()))
                .andExpect(jsonPath("$.name").value("REST Detail Test"))
                .andExpect(jsonPath("$.description").value("Test description"))
                .andExpect(jsonPath("$.courseCode").value("TEST101"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.category").value(nullValue()));
    }

    @Test
    void publishedQuizDetailsIncludeCategory() throws Exception {
        Category category = categoryRepository.save(new Category("Detail Category", "Category description"));
        Quiz quiz = new Quiz("Categorized Detail Test", "Test description", "TEST104", true);
        quiz.setCategory(category);
        quiz = quizRepository.save(quiz);

        mockMvc.perform(get("/api/quizzes/" + quiz.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category.id").value(category.getId().intValue()))
                .andExpect(jsonPath("$.category.name").value("Detail Category"))
                .andExpect(jsonPath("$.category.description").value("Category description"));
    }

    @Test
    void unpublishedQuizReturnsNotFound() throws Exception {
        Quiz quiz = quizRepository.save(
                new Quiz("Unpublished Test", "Draft quiz", "TEST102", false));

        mockMvc.perform(get("/api/quizzes/" + quiz.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void nonexistentQuizReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/quizzes/999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getQuestionsByQuizIdReturnsListOfQuestionsWhenQuizHasQuestions() throws Exception {

        Quiz quiz = quizRepository.save(
                new Quiz("Question Order Test", "Difficulty test", "TEST103", true));

        Question hard = questionRepository.save(
                new Question("Hard question", "Hard", quiz));

        Question easy = questionRepository.save(
                new Question("Easy question", "Easy", quiz));

        Question normal = questionRepository.save(
                new Question("Normal question", "Normal", quiz));

        AnswerOption correct = answerOptionRepository.save(
                new AnswerOption("Correct option", true, easy));

        AnswerOption incorrect = answerOptionRepository.save(
                new AnswerOption("Incorrect option", false, easy));
        AnswerOption normalOption = answerOptionRepository.save(
                new AnswerOption("Normal option", true, normal));
        AnswerOption hardOption = answerOptionRepository.save(
                new AnswerOption("Hard option", false, hard));

        mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/questions"))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(easy.getId().intValue()))
                .andExpect(jsonPath("$[1].id").value(normal.getId().intValue()))
                .andExpect(jsonPath("$[2].id").value(hard.getId().intValue()))

                // Verify difficulty ordering.
                .andExpect(jsonPath("$[0].questionText").value("Easy question"))
                .andExpect(jsonPath("$[1].questionText").value("Normal question"))
                .andExpect(jsonPath("$[2].questionText").value("Hard question"))

                .andExpect(jsonPath("$[0].difficulty").value("Easy"))
                .andExpect(jsonPath("$[1].difficulty").value("Normal"))
                .andExpect(jsonPath("$[2].difficulty").value("Hard"))

                // Verify answer options are included.
                .andExpect(jsonPath("$[0].answerOptions").isArray())
                .andExpect(jsonPath("$[0].answerOptions.length()").value(2))
                .andExpect(jsonPath("$[0].answerOptions[0].optionText")
                        .value("Correct option"))
                .andExpect(jsonPath("$[0].answerOptions[0].id").value(correct.getId().intValue()))
                .andExpect(jsonPath("$[0].answerOptions[1].id").value(incorrect.getId().intValue()))
                .andExpect(jsonPath("$[0].answerOptions[1].optionText").value("Incorrect option"))
                .andExpect(jsonPath("$[1].answerOptions.length()").value(1))
                .andExpect(jsonPath("$[1].answerOptions[0].id").value(normalOption.getId().intValue()))
                .andExpect(jsonPath("$[1].answerOptions[0].optionText").value("Normal option"))
                .andExpect(jsonPath("$[2].answerOptions.length()").value(1))
                .andExpect(jsonPath("$[2].answerOptions[0].id").value(hardOption.getId().intValue()))
                .andExpect(jsonPath("$[2].answerOptions[0].optionText").value("Hard option"))


                .andExpect(content().string(
                        not(containsString("isCorrect"))));
    }

    @Test
    void getQuestionsByQuizIdReturnsEmptyListWhenQuizDoesNotHaveQuestions() throws Exception {
        Quiz quiz = quizRepository.save(new Quiz("Empty quiz", "No questions", "EMPTY101", true));

        mockMvc.perform(get("/api/quizzes/{id}/questions", quiz.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getQuestionsByQuizIdReturnsErrorWhenQuizDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/quizzes/{id}/questions", 999999999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void unpublishedQuizQuestionsReturnNotFound() throws Exception {
        Quiz quiz = quizRepository.save(
                new Quiz("Draft Questions Test", "Draft", "TEST104", false));

        mockMvc.perform(get("/api/quizzes/" + quiz.getId() + "/questions"))
                .andExpect(status().isNotFound());
    }
}
