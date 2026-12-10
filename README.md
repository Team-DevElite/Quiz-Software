# Quizzer

[![CI](https://github.com/Team-DevElite/Quiz-Software/actions/workflows/ci.yml/badge.svg)](https://github.com/Team-DevElite/Quiz-Software/actions/workflows/ci.yml)

Quizzer is an educational quiz platform developed by **Team DevElite** for course SOF005AS3AE. This repository contains the Java backend, a server-rendered teacher dashboard, a quiz REST API, and a modern React/Vite student dashboard.

- **Teacher Dashboard (Live on Rahti):** [https://quiz-software-soft-dev-proj.2.rahtiapp.fi/](https://quiz-software-soft-dev-proj.2.rahtiapp.fi/)
- **Student Dashboard (Live on Render):** [https://quizzer-653j.onrender.com/](https://quizzer-653j.onrender.com/)

## Current features

- Create, list, edit, publish/unpublish, categorize, and delete quizzes through the teacher dashboard.
- Manage categories (create, list, assign to quizzes, and safely delete categories while keeping existing quizzes as uncategorized).
- Manage questions belonging to a quiz (view, add, and cascade delete).
- Manage answer options for questions (view, add, edit, and delete).
- Student Dashboard (React + TypeScript + Vite) displaying active, published quizzes with live search and filter, plus category browsing (`/categories` and `/categories/:id/quizzes`).
- Student quiz detail page (`/quizzes/:id`) with questions ordered Easy → Normal → Hard, full-row answer selection, per-question submission, and immediate feedback that locks the question, colors the chosen option and reveals the correct one. A sticky progress bar tracks answered/correct questions, and a score summary links to the results page once every question is answered. Submitted answers are saved in the browser's `localStorage` per quiz, so a refresh keeps answered questions locked; "Start over" or "Retake quiz" clears them (a retake submits new answers, which count toward the aggregate results). The header shows course and category badges, question count and a formatted date; the back link returns to the list the quiz was opened from (main or category). Quiz titles and Take Quiz buttons on both the main quiz list and category quiz list link to this page.
- Twelve REST operations for published quizzes, questions, categories, answer submission, and quiz reviews, with CORS enabled (`@CrossOrigin(origins = "*")`), validated answer/review requests, and applicable 400/403/404 responses. Missing and unpublished quiz details/questions/results/reviews return 404; submitting an answer to an unpublished quiz returns 403.
- Students can review a quiz from the quiz detail page's "Review this quiz" link, which opens `/quizzes/:id/review` (nickname, 1–5 rating from Useless to Excellent, and a written review, saved through `POST /api/quizzes/{quizId}/reviews`). Students can read reviews on the quiz detail page, newest first, including nickname, rating, comment and date, jump straight to the `#quiz-reviews` section via the "See Reviews" button on quiz cards in both the main and category quiz lists, and edit existing reviews inline (`PUT /api/quizzes/{quizId}/reviews/{reviewId}`). Students can delete reviews with confirmation (`DELETE /api/quizzes/{quizId}/reviews/{reviewId}`). The review section displays the count and average rating to one decimal place (0 reviews and 0.0 / 5 when empty); both refresh through the existing React Query cache after creating, editing or deleting a review. Review POST/PUT accept only integer JSON ratings from 1 to 5; fractional, missing, null and out-of-range ratings return 400.
- Quiz results page (`/quizzes/:id/results`) with total questions/submissions, per-question correct/wrong counts, and correct percentages (0% for unanswered questions). Results links are available on quiz cards in both quiz lists.
- SpringDoc OpenAPI documentation and Swagger UI with endpoint summaries, explicit array schemas, and a shared schema describing Spring Boot error responses.
- Automatic database seeder (`CommandLineRunner`) populating realistic demo quizzes (Scrum Framework, Java Fundamentals, DevOps draft) if the repository is empty on startup.
- Persist categories, quizzes, questions, answer options, submitted answers, and quiz reviews with Spring Data JPA. Deleting a quiz cascades through questions and options to submitted answers and also deletes the quiz's reviews.

Quiz results aggregate all submitted answers across users; they are not individual student scores or quiz attempts. Results include unanswered questions with zero counts.

## Tech stack and structure

| Component | Technology |
|---|---|
| Language | Java 21 (Maven compilation target) |
| Framework | Spring Boot 3.4.13 |
| Teacher dashboard | Spring MVC and Thymeleaf |
| Student dashboard | React 19, TypeScript, Vite, React Router, and TanStack Query |
| API documentation | SpringDoc OpenAPI 2.8.15 (`springdoc-openapi-starter-webmvc-ui`) and Swagger UI |
| Persistence | Spring Data JPA and Hibernate |
| Local database | H2, in memory |
| Rahti database profile | PostgreSQL with the runtime JDBC driver included |
| Build | Maven Wrapper & npm |
| Tests | JUnit 5, Spring Boot Test, and MockMvc |
| Container | Multi-stage Docker build using Java 25 images |

```text
Quiz-Software/
├── src/
│   ├── main/
│   │   ├── java/com/DevElite/Quiz/
│   │   │   ├── config/                       # Generated review OpenAPI schema corrections
│   │   │   ├── domain/                       # JPA entities and repositories
│   │   │   ├── service/                      # Quiz, category, answer option, answer submission, and review logic
│   │   │   ├── web/                          # Four MVC controllers and four REST controllers
│   │   │   │   └── dto/                      # Quiz/question/option, answer, and review DTOs, plus SpringErrorResponse
│   │   │   └── QuizApplication.java          # Spring Boot entry point & database seeder
│   │   └── resources/
│   │       ├── templates/                    # Thymeleaf teacher dashboard templates
│   │       ├── application.properties        # Local development config (in-memory H2)
│   │       └── application-rahti.properties  # Rahti cloud deployment profile (PostgreSQL)
│   └── test/
│       ├── java/com/DevElite/Quiz/
│       │   ├── IsolatedDatabaseTest.java     # Shared test profile, datasource guard, cleanup and rollback
│       │   ├── QuizApplicationTests.java     # Startup, persistence, hierarchy, MVC and published quiz checks
│       │   └── *Tests.java                   # Database isolation, categories, quiz details/results, REST answers/reviews
│       └── resources/application.properties  # Dedicated in-memory H2 test configuration
├── frontend/                                 # Student dashboard (React + TypeScript + Vite)
│   ├── src/
│   │   ├── components/                       # Layout (header + nav), PageStates, QuestionCard, QuizCard, QuizList, QuizReviews
│   │   ├── pages/                            # QuizListPage, QuizDetailPage, QuizResultsPage, ReviewPage, CategoryListPage, CategoryQuizListPage, NotFoundPage
│   │   ├── services/                         # api.ts (GET/POST/PUT/DELETE, base URL, errors), quizService, categoryService, answerService, reviewService
│   │   ├── utils/                            # backLink.ts, format.ts, savedAnswers.ts
│   │   ├── App.tsx                           # react-router-dom route table
│   │   ├── types.ts                          # Category, Quiz, QuizDetail, QuizQuestion, AnswerOption, QuestionResult; service types in answerService/reviewService
│   │   └── main.tsx                          # React DOM entry point & TanStack QueryClientProvider
│   ├── package.json                          # Frontend dependencies and scripts
│   └── vite.config.ts                        # Vite build configuration
├── Dockerfile                                # Multi-stage container build (Java 25)
└── pom.xml                                   # Maven project build & dependencies
```

The domain hierarchy is `Category → Quiz → Question → AnswerOption → Answer`, plus `Quiz → Review`, with an optional category per quiz, each submitted answer referencing one option, and each review referencing one quiz. MVC controllers render HTML; the four REST controllers return JSON. `Category.quizzes`, `Quiz.questions`, and `Question.answerOptions` use `@JsonIgnore` to prevent recursive entity JSON. The questions endpoint uses DTOs to include option IDs and text without exposing `isCorrect`.

Category persistence is available through `CategoryRepository` (standard CRUD and exact-name lookup). `Category` has an identity-generated `id`, required non-null `name`, optional `description`, and an inverse quiz collection. `Quiz.category` owns the nullable `category_id` foreign key; existing quizzes remain uncategorized. Category relationships have no cascading deletion or orphan removal. Referencing quizzes must be explicitly detached before deleting a category. Students can read categories and published quizzes per category through `CategoryRestController` (`/api/categories`, `/api/categories/{id}`, `/api/categories/{id}/quizzes`). CategoryService provides validated persistence, reads, and `@Transactional` deletion with quiz detachment. Teachers can create categories at `/categories/add` (required name, optional description, maximum 255 characters each), browse categories at `/categories`, and delete categories via `/categories/delete/{id}` (with a confirmation prompt, detaching linked quizzes so they survive as uncategorized). Invalid submissions preserve entered values and show field errors; successful creation redirects to the list. Demo categories (Agile, Programming, Cloud & DevOps) are seeded only when the category repository is empty, independently of existing quizzes. Teachers can navigate between Quizzes and Categories, assign or clear a category in the quiz add/edit forms, and see the category (or Uncategorized) in the quiz list. Invalid category IDs redisplay the form with an error. Newly seeded demo quizzes are linked to their matching categories; existing quizzes are not reassigned.

## Data model

```mermaid
erDiagram
    CATEGORY |o--o{ QUIZ : "categorizes (optional category)"
    QUIZ |o--o{ QUESTION : "contains (nullable parent FK)"
    QUESTION |o--o{ ANSWER_OPTION : "contains (nullable parent FK)"
    ANSWER_OPTION ||--o{ ANSWER : "receives (1:N)"
    QUIZ ||--o{ REVIEW : "is reviewed by (1:N)"

    CATEGORY {
        Long id PK
        String name
        String description
    }

    QUIZ {
        Long id PK
        String name
        String description
        String courseCode
        Boolean isPublished
        LocalDate createdAt
        Long category_id FK "nullable"
    }

    QUESTION {
        Long id PK
        String questionText
        String difficulty "Easy | Normal | Hard"
        Long quiz_id FK "nullable"
    }

    ANSWER_OPTION {
        Long id PK
        String optionText
        Boolean isCorrect
        Long question_id FK "nullable"
    }

    ANSWER {
        Long id PK
        Long answer_option_id FK "required"
        LocalDateTime answeredAt "required"
    }

    REVIEW {
        Long id PK
        Long quiz_id FK "required"
        String nickname "required, max 50"
        int rating "1-5"
        String comment "required, max 1000"
        LocalDateTime createdAt "required"
    }
```

- **`Category`**: `id` (auto-generated PK), `name` (required, non-null), `description` (optional). Has an inverse `@OneToMany` list of `Quiz` entities annotated with `@JsonIgnore` and **no** cascade delete or orphan removal — quizzes must be explicitly detached before deleting a category.
- **`Quiz`**: `id` (auto-generated PK), `name`, `description`, `courseCode`, `isPublished` (defaults to `false`), `createdAt` (defaults to current date), and an optional nullable `category` (`category_id` FK). Owns `@OneToMany` `questions` with `CascadeType.ALL`, `orphanRemoval = true`, and `@JsonIgnore`.
- **`Question`**: `id` (auto-generated PK), `questionText`, `difficulty` (`"Easy"`, `"Normal"`, or `"Hard"`, defaulting to `"Normal"`), and parent `quiz` (`quiz_id` FK with `@OnDelete(CASCADE)`). Owns `@OneToMany` `answerOptions` with `CascadeType.ALL`, `orphanRemoval = true`, and `@JsonIgnore`.
- **`AnswerOption`**: `id` (auto-generated PK), `optionText`, `isCorrect` (defaults to `false`), and parent `question` (`question_id` FK with `@OnDelete(CASCADE)`).

- **`Answer`**: `id` (auto-generated PK), required `answerOption` (`answer_option_id`, `@ManyToOne(optional = false)`), and non-null `answeredAt` (`LocalDateTime`, initialized by the constructor or `@PrePersist`). Many submitted answers can reference one option. `AnswerRepository` provides CRUD persistence; `AnswerService` saves submissions and returns correctness feedback through `AnswerResponseDto`. No student identity or quiz-attempt grouping is stored.

- **`Review`**: `id` (auto-generated PK), required `quiz` (`quiz_id`, `@ManyToOne(optional = false)` with `@OnDelete(CASCADE)`), `nickname` (required, up to 50 characters), `rating` (integer, 1–5), `comment` (required, up to 1000 characters) and `createdAt`. Created by `ReviewService` through `POST /api/quizzes/{quizId}/reviews` and updated through `PUT /api/quizzes/{quizId}/reviews/{reviewId}` (preserving `createdAt`) for published quizzes only. `DELETE /api/quizzes/{quizId}/reviews/{reviewId}` removes a review with 204 and no response body; missing/unpublished quizzes and missing/mismatched reviews return 404. Reviews carry a chosen nickname without authenticated ownership. Deleting a quiz removes its reviews.

Deleting an answer option removes its submitted answers through the database foreign key’s `@OnDelete(CASCADE)`. Deleting a question or quiz also cascades through its descendants to answers, and deleting a quiz removes its reviews (`Review.quiz` is required with `nullable = false` and `@OnDelete(CASCADE)`). Category deletion only detaches quizzes; it preserves their questions, options, answers, and reviews. The diagram reflects the JPA foreign-key nullability: `Question.quiz` and `AnswerOption.question` permit null at the mapping level, although the teacher creation routes assign their parent. `Answer.answerOption` and `Review.quiz` are required.

## Developer guide

### Backend

Install **JDK 21 or a compatible newer JDK** and Git. Maven is downloaded by the wrapper on first use; a separate Maven installation is not required. Check your Java installation with `java -version`.

```bash
git clone https://github.com/Team-DevElite/Quiz-Software.git
cd Quiz-Software
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

| Service | Local URL |
|---|---|
| Teacher dashboard | http://localhost:8080/ |
| Quiz list | http://localhost:8080/quizzes |
| REST API | http://localhost:8080/api/quizzes |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Student dashboard | http://localhost:5173/ |
| H2 console | http://localhost:8080/h2-console |

Use these credentials in the H2 console:

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: leave blank

Local data is lost when the application stops. To use another HTTP port, run `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` and adjust the URLs accordingly.

### Frontend

To run the React/Vite student dashboard:

```bash
cd frontend
npm install
npm run dev
```

The frontend will be available at [http://localhost:5173/](http://localhost:5173/) and connects to the backend at `http://localhost:8080` (configured in `frontend/.env`; production builds default to Rahti via `frontend/.env.production`). Set `VITE_BACKEND_URL` in `frontend/.env.local` to override the backend URL locally; Vite reads this value at development startup/build time.

| Frontend route | Page |
|---|---|
| `/` | Published quizzes with search; each card exposes Take Quiz, Results, and See Reviews (`#quiz-reviews`) links |
| `/quizzes/:id` | Quiz metadata, "Review this quiz" link, student reviews (`#quiz-reviews`) with count, one-decimal average, inline editing and deletion, ordered questions/options, answer submission with correct-answer reveal, progress bar and score summary |
| `/quizzes/:id/results` | Aggregate quiz and per-question submission statistics |
| `/quizzes/:id/review` | "Add a review" form: nickname, 1–5 rating and written review |
| `/categories` | Categories with links to their quiz lists |
| `/categories/:id/quizzes` | Category details and published quizzes with Take Quiz, Results, and See Reviews links |
| `*` | Not-found page for unmatched routes |

Because the dashboard uses client-side routing, a static host must rewrite unknown paths to `/index.html` (on Render: rewrite `/*` → `/index.html`).

### Tests and packaging

Run the complete backend suite from the repository root:

```bash
./mvnw test
```

Windows PowerShell equivalent:

```powershell
.\mvnw.cmd test
```

The 77 backend tests use **JUnit 5**, Spring Boot Test and **MockMvc** integration testing. Coverage includes published quiz filtering, empty/missing question lists and nested answer options without correctness flags, answer submission/persistence and 400/403/404 rejection cases, category browsing/management, quiz result aggregation, all four review operations, strict rating validation, cascade deletion, and generated Swagger/OpenAPI contracts.

`src/test/resources/application.properties` defines `jdbc:h2:mem:quizzer-test;DB_CLOSE_ON_EXIT=FALSE;AUTO_RECONNECT=TRUE`, separately from the runtime database. All database test classes inherit `IsolatedDatabaseTest`, which selects the `test` profile, pins test properties above runtime datasource settings and refuses unexpected profiles/settings before bean creation. Tests do not modify development or production databases. Each test starts with child-first cleanup (including startup demo data) inside a transaction that rolls back afterward; seed-specific tests provide explicit fixtures. No temporary audit profile or manual database overrides are needed. `TestDatabaseIsolationTests` verifies the effective H2 connection and clean starting state.

Frontend checks, from `frontend/`:

```bash
npm run lint
npm run build
```

The CI workflow runs backend Maven verification on Java 21 and frontend install/lint/build on Node.js 24. To package and run the backend from the root:

```bash
./mvnw clean package
java -jar target/Quiz-0.0.1-SNAPSHOT.jar
```

On Windows use `.\mvnw.cmd clean package` instead.

## Teacher dashboard routes

Category creation: `GET /categories/add` displays the form; `POST /categories/add` validates and saves. `GET /categories` displays the basic category list.

| Method | Path | Purpose |
|---|---|---|
| GET | `/` or `/quizzes` | List quizzes |
| GET / POST | `/quizzes/add` | Display / submit quiz creation form |
| GET / POST | `/quizzes/edit/{id}` | Display / submit quiz edit form |
| GET | `/quizzes/delete/{id}` | Delete a quiz, its questions, options, submitted answers, and reviews |
| GET | `/quizzes/{quizId}/questions` | List a quiz's questions |
| GET / POST | `/quizzes/{quizId}/questions/add` | Display / submit question creation form |
| GET | `/questions/delete/{id}` | Delete a question and its options and answers |
| GET | `/questions/{questionId}/options` | List answer options |
| GET / POST | `/questions/{questionId}/options/add` | Display / submit answer option form |
| GET / POST | `/options/edit/{id}` | Display / submit answer option edit form |
| GET | `/options/delete/{id}` | Delete an answer option and its submitted answers |
| GET | `/categories` | List categories |
| GET / POST | `/categories/add` | Display / submit category creation form |
| GET | `/categories/delete/{id}` | Detach linked quizzes and delete a category |

## REST API

The REST API documentation is available through Swagger UI.

[Swagger API Documentation](https://quiz-software-soft-dev-proj.2.rahtiapp.fi/swagger-ui/index.html)

| Method | Path | Behavior and responses |
|---|---|---|
| GET | `/api/quizzes` | 200: array of published quizzes; `[]` when none are published |
| GET | `/api/quizzes/{id}` | 200: quiz ID, name, description, course code, creation date and `category` (`{id, name, description}` or null); 400: invalid ID; 404: missing or unpublished quiz |
| GET | `/api/quizzes/{id}/questions` | 200: array of questions ordered Easy → Normal → Hard (other values last), with option IDs/text and no correctness flags; 400: invalid ID; 404: missing or unpublished quiz |
| GET | `/api/quizzes/{id}/results` | 200: array of per-question total/correct/wrong answer counts, including zeros for unanswered questions; 400: invalid ID; 404: missing or unpublished quiz |
| GET | `/api/quizzes/{quizId}/reviews` | Reviews newest first (ID descending for timestamp ties), with ID, quiz ID, nickname, rating, comment and `createdAt`; 200: array (empty when no reviews); 400: invalid quiz ID; 404: missing or unpublished quiz |
| POST | `/api/quizzes/{quizId}/reviews` | Accept `{"nickname": "...", "rating": 4, "comment": "..."}` (nickname and comment required and nonblank, max 50/1000 characters; rating required, integer JSON 1–5; fractional values rejected with 400); 201: saved review ID, quiz ID, nickname, rating, comment and `createdAt`; 400: invalid quiz ID or missing/invalid nickname, rating or comment; 404: missing or unpublished quiz |
| PUT | `/api/quizzes/{quizId}/reviews/{reviewId}` | Accept `{"nickname": "...", "rating": 4, "comment": "..."}` (nickname and comment required and nonblank, max 50/1000 characters; rating required, integer JSON 1–5; fractional values rejected with 400); 200: updated review ID, quiz ID, nickname, rating, comment and preserved `createdAt`; 400: invalid quiz/review ID or missing/invalid nickname, rating or comment; 404: missing/unpublished quiz or missing/mismatched review |
| DELETE | `/api/quizzes/{quizId}/reviews/{reviewId}` | 204: review removed, no response body; 400: malformed quiz/review ID; 404: missing/unpublished quiz or missing/mismatched review |
| POST | `/api/answers` | Accept `{"answerOptionId": 1}`; 201: saved answer ID, option ID, question ID, `isCorrect` and `correctAnswerOptionId` (null if no option is marked correct); 400: missing/malformed body or missing/null/invalid option ID; 403: unpublished quiz; 404: missing option |
| GET | `/api/categories` | 200: array of categories (`id`, `name`, `description`); `[]` when none exist |
| GET | `/api/categories/{id}` | 200: category object; 400: invalid ID; 404: missing category |
| GET | `/api/categories/{id}/quizzes` | 200: array of published quizzes in the category, including `[]` when none; 400: invalid ID; 404: missing category |

All twelve operations allow cross-origin requests through `@CrossOrigin(origins = "*")`. Numeric path IDs must fit a Java `Long`. `POST /api/quizzes` is not implemented.

OpenAPI JSON is available at `/v3/api-docs`; Swagger UI is at `/swagger-ui/index.html`. Annotations document array item types and the default Spring Boot error body (`timestamp`, `status`, `error`, `path`, and configuration-dependent `message`, `trace`, and validation `errors`). `SpringErrorResponse` is a documentation-only schema; Spring Boot still produces error responses.

List published quizzes:

```bash
curl http://localhost:8080/api/quizzes
```

`GET /api/quizzes` filters out unpublished draft quizzes, exposing only published assessments to the student dashboard. Cross-origin requests from the React frontend are allowed. Each quiz includes its `category` as a flat object (`id`, `name`, `description`) or `null` when uncategorized; the student quiz cards show it as a badge.

## Containers and Rahti configuration

Build and run the local H2 configuration with Docker:

```bash
docker build -t quizzer .
docker run --rm -p 8080:8080 quizzer
```

The Dockerfile uses Java 25 build/runtime images, exposes port 8080, and skips tests during image creation. Run the Maven tests separately before building a release image. Container data uses the same in-memory H2 defaults unless another profile is activated.

`application-rahti.properties` defines a PostgreSQL configuration for the `rahti` profile:

| Environment variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Set to `rahti` to activate this configuration |
| `DB_SERVICE_HOST` | PostgreSQL host |
| `DB_SERVICE_PORT` | PostgreSQL port |
| `DB_NAME` | Database name |
| `DB_USER` | Database username |
| `DB_PASSWORD` | Database password |

`pom.xml` includes `org.postgresql:postgresql` with runtime scope, so the PostgreSQL JDBC driver is available in the packaged application. Activating `rahti` selects the PostgreSQL URL and driver; all five `DB_*` values above must be supplied by the deployment. The Dockerfile does not activate this profile or provision PostgreSQL.

The profile enables SQL logging, DDL generation, and Hibernate `ddl-auto=update`, and includes error messages in responses. It inherits `spring.h2.console.enabled=true` from the default configuration; set `SPRING_H2_CONSOLE_ENABLED=false` in the Rahti environment to disable the console. PostgreSQL persistence depends on the database service and its storage configuration, which are not defined in this repository. No Rahti deployment manifests or Render rewrite configuration are checked in, so profile activation, database storage, SPA rewrites, and the deployed application revision must be verified in the hosting services.

Production links are preserved: [Quizzer on Rahti](https://quiz-software-soft-dev-proj.2.rahtiapp.fi/) and the Swagger link above. Sprint 3 functionality is implemented in the current repository, including changes on `main`; this documentation does not establish a Sprint 3 production deployment or published release. [Sprint 3 release notes](./RELEASE_NOTES.md) are prepared for a future release. Verify the deployed revision separately before claiming these features are live.

## Retrospectives

- **Sprint 1 Retrospective (Mad / Sad / Glad):** [Flinga board](https://edu.flinga.fi/s/ETS4JQN)
- **Sprint 2 Retrospective (Mad / Sad / Glad / Action):** [Flinga board](https://edu.flinga.fi/s/ETLM488)

## Team and project documentation

- [Samir B K](https://github.com/Samir-BK)
- [Prastab Parajuli](https://github.com/Prastab-Parajuli)
- [Toluwalase Ayoola](https://github.com/A2p3kt)
- [Sakibul Islam](https://github.com/sakibul2024)

[Team backlog and sprint board](https://github.com/orgs/Team-DevElite/projects/1) (may require an authorized GitHub account; an unauthenticated link check returned 404).

- [AGENT.md](./AGENT.md): contributor workflow and architectural guidelines.
- [PROJECT_SPEC.md](./PROJECT_SPEC.md): product backlog and intended design.
- [PLAN.md](./PLAN.md): sprint tasks and implementation roadmap.

## License

This project is licensed under the [MIT License](./LICENSE). Copyright (c) 2026 Team DevElite.
