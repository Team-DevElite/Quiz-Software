package com.DevElite.Quiz;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.DevElite.Quiz.domain.AnswerOption;
import com.DevElite.Quiz.domain.AnswerOptionRepository;
import com.DevElite.Quiz.domain.Question;
import com.DevElite.Quiz.domain.QuestionRepository;
import com.DevElite.Quiz.domain.Quiz;
import com.DevElite.Quiz.domain.QuizRepository;
import com.DevElite.Quiz.service.QuizService;

import jakarta.persistence.EntityManager;

/**
 * Integration test suite for Quizzer backend application.
 * 
 * <p>
 * Tests Spring context loading, service layer persistence, entity
 * relationships,
 * repository query methods, and cascade deletion across the Quiz -> Question ->
 * AnswerOption hierarchy.
 * </p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class QuizApplicationTests extends IsolatedDatabaseTest {

	@Autowired
	private EntityManager entityManager;

	private final QuizService quizService;
	private final QuizRepository quizRepository;
	private final QuestionRepository questionRepository;
	private final AnswerOptionRepository answerOptionRepository;
	private final MockMvc mockMvc;

	/**
	 * Constructor injection for Spring Boot integration test dependencies.
	 */
	@Autowired
	QuizApplicationTests(QuizService quizService,
			QuizRepository quizRepository,
			QuestionRepository questionRepository,
			AnswerOptionRepository answerOptionRepository,
			MockMvc mockMvc) {
		this.quizService = quizService;
		this.quizRepository = quizRepository;
		this.questionRepository = questionRepository;
		this.answerOptionRepository = answerOptionRepository;
		this.mockMvc = mockMvc;
	}

	/**
	 * Verifies that the Spring Boot ApplicationContext loads successfully.
	 */
	@Test
	void contextLoads() {
	}

	/**
	 * Tests adding a basic Quiz to the database via quizService and verifying its
	 * retrieval.
	 */
	@Test
	void addsQuizToDatabase() {
		Quiz quiz = new Quiz("Backend Engineering", "Backend quiz", "BE101", false);

		Quiz savedQuiz = quizService.saveQuiz(quiz);

		assertNotNull(savedQuiz.getId());
		assertNotNull(savedQuiz.getCreatedAt());
		assertEquals("Backend Engineering", quizRepository.findById(savedQuiz.getId()).orElseThrow().getName());
	}

	/**
	 * Tests the full three-tier domain hierarchy (Quiz -> Question ->
	 * AnswerOption), bidirectional associations, query methods, and cascade
	 * deletion.
	 */
	@Test
	void testEntityHierarchyAndCascade() {
		// 1. Create Quiz entity
		Quiz quiz = new Quiz("Scrum Framework", "Learn Scrum", "SOF005AS3AE", true);

		// 2. Create Question entity and attach to Quiz
		Question question = new Question("What is Sprint Retrospective?", "Normal", quiz);
		quiz.addQuestion(question);

		// 3. Create AnswerOption entities and attach to Question
		AnswerOption opt1 = new AnswerOption("Improve the team's process", true, question);
		AnswerOption opt2 = new AnswerOption("Write more code", false, question);
		question.addAnswerOption(opt1);
		question.addAnswerOption(opt2);

		// 4. Save via root Quiz (CascadeType.ALL automatically cascades to Question and
		// AnswerOption)
		Quiz savedQuiz = quizRepository.save(quiz);
		assertNotNull(savedQuiz.getId());
		Long savedQuizId = savedQuiz.getId();

		// Verify that questions were persisted via cascade
		List<Question> questions = questionRepository.findByQuizId(savedQuizId);
		assertEquals(1, questions.size());
		Long savedQuestionId = questions.get(0).getId();

		// Verify that answer options were persisted via cascade
		List<AnswerOption> options = answerOptionRepository.findByQuestionId(savedQuestionId);
		assertEquals(2, options.size());

		// Verify custom repository query for published quizzes
		List<Quiz> publishedQuizzes = quizRepository.findByIsPublishedTrue();
		assertTrue(publishedQuizzes.stream().anyMatch(q -> q.getId().equals(savedQuizId)));

		// 5. Test Cascade Deletion
		quizRepository.delete(savedQuiz);

		assertFalse(quizRepository.findById(savedQuizId).isPresent());
		assertEquals(0, questionRepository.findByQuizId(savedQuizId).size());
		assertEquals(0, answerOptionRepository.findByQuestionId(savedQuestionId).size());
	}

	/**
	 * Tests QuizController endpoints (GET / and GET /quizzes) for User Story 2.
	 * Verifies HTTP 200 OK, view name "quizzes", and model attribute "quizzes".
	 */
	@Test
	void testQuizListEndpoints() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(view().name("quizzes"))
				.andExpect(model().attributeExists("quizzes"));

		mockMvc.perform(get("/quizzes"))
				.andExpect(status().isOk())
				.andExpect(view().name("quizzes"))
				.andExpect(model().attributeExists("quizzes"));
	}

	/**
	 * Tests QuizController endpoints for creating a Quiz (User Story 1):
	 * - GET /quizzes/add displays the empty form.
	 * - POST /quizzes/add saves the quiz and redirects to /quizzes.
	 */
	@Test
	void testAddQuizEndpoints() throws Exception {
		// 1. Verify GET /quizzes/add
		mockMvc.perform(get("/quizzes/add"))
				.andExpect(status().isOk())
				.andExpect(view().name("add-quiz"))
				.andExpect(model().attributeExists("quiz"));

		// 2. Verify POST /quizzes/add
		mockMvc.perform(post("/quizzes/add")
				.param("name", "Software Architecture")
				.param("courseCode", "SW101")
				.param("description", "Design patterns and clean code")
				.param("isPublished", "true"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/quizzes"));

		// 3. Verify quiz is in the database
		List<Quiz> matches = quizRepository.findByName("Software Architecture");
		assertFalse(matches.isEmpty());
		assertEquals("SW101", matches.get(0).getCourseCode());
		assertTrue(matches.get(0).getIsPublished());
		assertNotNull(matches.get(0).getCreatedAt());
	}

	/**
	 * Tests QuizController endpoints for editing a Quiz (User Story 3):
	 * - GET /quizzes/edit/{id} loads the edit form pre-populated.
	 * - POST /quizzes/edit/{id} updates the quiz attributes and redirects.
	 */
	@Test
	void testEditQuizEndpoints() throws Exception {
		// 1. Seed a quiz to edit
		Quiz quiz = quizService.saveQuiz(new Quiz("DevOps Basics", "Intro to CI/CD", "DO101", false));
		Long quizId = quiz.getId();

		// 2. Verify GET /quizzes/edit/{id}
		mockMvc.perform(get("/quizzes/edit/" + quizId))
				.andExpect(status().isOk())
				.andExpect(view().name("edit-quiz"))
				.andExpect(model().attributeExists("quiz"));

		// Thymeleaf may auto-grow a null category for form binding. A separate POST
		// must not reuse that managed view model through the test's shared transaction.
		entityManager.clear();

		// 3. Verify POST /quizzes/edit/{id} updates values
		mockMvc.perform(post("/quizzes/edit/" + quizId)
				.param("name", "Advanced DevOps")
				.param("courseCode", "DO202")
				.param("description", "Kubernetes and GitOps")
				.param("isPublished", "true"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/quizzes"));

		// 4. Verify database reflects changes
		entityManager.flush();
		entityManager.clear();
		Quiz updated = quizService.getQuizById(quizId).orElseThrow();
		assertEquals("Advanced DevOps", updated.getName());
		assertEquals("DO202", updated.getCourseCode());
		assertEquals("Kubernetes and GitOps", updated.getDescription());
		assertTrue(updated.getIsPublished());
	}

	/**
	 * Tests QuizController endpoint for deleting a Quiz (User Story 4):
	 * - GET /quizzes/delete/{id} removes the quiz and redirects to /quizzes.
	 */
	@Test
	void testDeleteQuizEndpoint() throws Exception {
		// 1. Seed a quiz to delete
		Quiz quiz = quizService.saveQuiz(new Quiz("Temporary Quiz", "To be deleted", "TMP001", false));
		Long quizId = quiz.getId();
		assertTrue(quizRepository.findById(quizId).isPresent());

		// 2. Perform GET /quizzes/delete/{id}
		mockMvc.perform(get("/quizzes/delete/" + quizId))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/quizzes"));

		// 3. Verify quiz is removed from database
		assertFalse(quizRepository.findById(quizId).isPresent());
	}

	/**
	 * Tests QuestionController endpoints for User Stories 5, 6, and 7:
	 * - GET /quizzes/{quizId}/questions lists questions for a quiz.
	 * - GET /quizzes/{quizId}/questions/add displays the add question form.
	 * - POST /quizzes/{quizId}/questions/add creates a question linked to the quiz.
	 * - GET /questions/delete/{id} deletes the question and redirects to quiz
	 * questions list.
	 */
	@Test
	void testQuestionEndpoints() throws Exception {
		// 1. Setup parent Quiz
		Quiz quiz = quizService.saveQuiz(new Quiz("Cloud Native", "Microservices and K8s", "CN101", true));
		Long quizId = quiz.getId();

		// 2. Test GET /quizzes/{quizId}/questions
		mockMvc.perform(get("/quizzes/" + quizId + "/questions"))
				.andExpect(status().isOk())
				.andExpect(view().name("questions"))
				.andExpect(model().attributeExists("quiz", "questions"));

		// 3. Test GET /quizzes/{quizId}/questions/add
		mockMvc.perform(get("/quizzes/" + quizId + "/questions/add"))
				.andExpect(status().isOk())
				.andExpect(view().name("add-question"))
				.andExpect(model().attributeExists("quiz", "question"));

		// 4. Test POST /quizzes/{quizId}/questions/add
		mockMvc.perform(post("/quizzes/" + quizId + "/questions/add")
				.param("questionText", "What is a Pod in Kubernetes?")
				.param("difficulty", "Normal"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/quizzes/" + quizId + "/questions"));

		List<Question> questions = questionRepository.findByQuizId(quizId);
		assertEquals(1, questions.size());
		Question createdQuestion = questions.get(0);
		assertEquals("What is a Pod in Kubernetes?", createdQuestion.getQuestionText());
		assertEquals("Normal", createdQuestion.getDifficulty());
		assertEquals(quizId, createdQuestion.getQuiz().getId());

		// 5. Test GET /questions/delete/{id}
		Long questionId = createdQuestion.getId();
		mockMvc.perform(get("/questions/delete/" + questionId))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/quizzes/" + quizId + "/questions"));

		assertFalse(questionRepository.findById(questionId).isPresent());
		assertEquals(0, questionRepository.findByQuizId(quizId).size());
	}

	/**
	 * Tests AnswerOptionController endpoints for User Stories 8, 9, and 10:
	 * - GET /questions/{questionId}/options lists options.
	 * - GET /questions/{questionId}/options/add displays the add option form.
	 * - POST /questions/{questionId}/options/add persists the new option.
	 * - GET /options/edit/{id} displays the edit option form.
	 * - POST /options/edit/{id} updates option text and isCorrect status.
	 * - GET /options/delete/{id} deletes the option.
	 */
	@Test
	void testAnswerOptionEndpoints() throws Exception {
		// 1. Setup Quiz and Question
		Quiz quiz = quizService.saveQuiz(new Quiz("Agile Methods", "Scrum and Kanban", "AG101", true));
		Question question = questionRepository.save(new Question("Who facilitates Scrum events?", "Easy", quiz));
		Long questionId = question.getId();

		// 2. Test GET /questions/{questionId}/options
		mockMvc.perform(get("/questions/" + questionId + "/options"))
				.andExpect(status().isOk())
				.andExpect(view().name("options"))
				.andExpect(model().attributeExists("question", "options"));

		// 3. Test GET /questions/{questionId}/options/add
		mockMvc.perform(get("/questions/" + questionId + "/options/add"))
				.andExpect(status().isOk())
				.andExpect(view().name("add-option"))
				.andExpect(model().attributeExists("question", "option"));

		// 4. Test POST /questions/{questionId}/options/add
		mockMvc.perform(post("/questions/" + questionId + "/options/add")
				.param("optionText", "Scrum Master")
				.param("isCorrect", "true"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/questions/" + questionId + "/options"));

		List<AnswerOption> options = answerOptionRepository.findByQuestionId(questionId);
		assertEquals(1, options.size());
		AnswerOption savedOpt = options.get(0);
		assertEquals("Scrum Master", savedOpt.getOptionText());
		assertTrue(savedOpt.getIsCorrect());

		// 5. Test GET /options/edit/{id}
		Long optionId = savedOpt.getId();
		mockMvc.perform(get("/options/edit/" + optionId))
				.andExpect(status().isOk())
				.andExpect(view().name("edit-option"))
				.andExpect(model().attributeExists("option", "question"));

		// 6. Test POST /options/edit/{id}
		mockMvc.perform(post("/options/edit/" + optionId)
				.param("optionText", "The Scrum Master")
				.param("isCorrect", "true"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/questions/" + questionId + "/options"));

		AnswerOption updatedOpt = answerOptionRepository.findById(optionId).orElseThrow();
		assertEquals("The Scrum Master", updatedOpt.getOptionText());
		assertTrue(updatedOpt.getIsCorrect());

		// 7. Test GET /options/delete/{id}
		mockMvc.perform(get("/options/delete/" + optionId))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/questions/" + questionId + "/options"));

		assertFalse(answerOptionRepository.findById(optionId).isPresent());
		assertEquals(0, answerOptionRepository.findByQuestionId(questionId).size());
	}

	/** An empty database produces an empty student quiz list. */
	@Test
	void getAllQuizzesReturnsEmptyListWhenNoQuizzesExist() throws Exception {
		assertEquals(0L, quizRepository.count());

		mockMvc.perform(get("/api/quizzes"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));
	}

	/** Published quizzes serialize safely even when they have child entities. */
	@Test
	void getAllQuizzesReturnsListOfQuizzesWhenPublishedQuizzesExist() throws Exception {
		Quiz first = new Quiz("Published Microservices", "Spring Cloud architecture", "MS101", true);
		Question question = new Question("What is service discovery?", "Easy", first);
		first.addQuestion(question);
		question.addAnswerOption(new AnswerOption("Locating microservices dynamically", true, question));
		quizRepository.save(first);
		Quiz second = quizRepository.save(new Quiz("Published Java", "Core Java", "JAVA101", true));

		mockMvc.perform(get("/api/quizzes").header("Origin", "http://localhost:5173"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "*"))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[?(@.id == " + first.getId() + ")].name").value(first.getName()))
				.andExpect(jsonPath("$[?(@.id == " + first.getId() + ")].description").value(first.getDescription()))
				.andExpect(jsonPath("$[?(@.id == " + first.getId() + ")].courseCode").value(first.getCourseCode()))
				.andExpect(jsonPath("$[?(@.id == " + first.getId() + ")].isPublished").value(true))
				.andExpect(jsonPath("$[?(@.id == " + second.getId() + ")].name").value(second.getName()))
				.andExpect(jsonPath("$[?(@.id == " + second.getId() + ")].isPublished").value(true));
	}

	/** Draft quizzes must never appear in the student quiz list. */
	@Test
	void getAllQuizzesDoesNotReturnUnpublishedQuizzes() throws Exception {
		Quiz published = quizRepository.save(new Quiz("Published Quiz", "Visible", "PUB101", true));
		Quiz draft = quizRepository.save(new Quiz("Draft Quiz", "Work in progress", "DR101", false));

		mockMvc.perform(get("/api/quizzes"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(published.getId().intValue()))
				.andExpect(jsonPath("$[0].name").value(published.getName()))
				.andExpect(jsonPath("$[0].isPublished").value(true))
				.andExpect(jsonPath("$[?(@.id == " + draft.getId() + ")]").doesNotExist())
				.andExpect(jsonPath("$[?(@.name == 'Draft Quiz')]").doesNotExist());
	}
}
