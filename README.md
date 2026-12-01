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
- REST API endpoints for published quizzes (`GET /api/quizzes`) and categories (`GET /api/categories`, `GET /api/categories/{id}`, `GET /api/categories/{id}/quizzes`) with CORS enabled (`@CrossOrigin(origins = "*")`).
- Automatic database seeder (`CommandLineRunner`) populating realistic demo quizzes (Scrum Framework, Java Fundamentals, DevOps draft) if the repository is empty on startup.
- Persist quizzes, questions, and answer options with Spring Data JPA. Deleting a quiz cascades to its questions and answer options.

## Tech stack and structure

| Component | Technology |
|---|---|
| Language | Java 21 (Maven compilation target) |
| Framework | Spring Boot 3.4.13 |
| Teacher dashboard | Spring MVC and Thymeleaf |
| Student dashboard | React 19, TypeScript, and Vite |
| Persistence | Spring Data JPA and Hibernate |
| Local database | H2, in memory |
| Build | Maven Wrapper & npm |
| Tests | JUnit 5, Spring Boot Test, and MockMvc |
| Container | Multi-stage Docker build using Java 25 images |

```text
Quiz-Software/
├── src/
│   ├── main/
│   │   ├── java/com/DevElite/Quiz/
│   │   │   ├── domain/                       # JPA entities and repositories
│   │   │   ├── service/                      # Quiz and answer option business logic
│   │   │   ├── web/                          # MVC and REST controllers
│   │   │   └── QuizApplication.java          # Spring Boot entry point & database seeder
│   │   └── resources/
│   │       ├── templates/                    # Thymeleaf teacher dashboard templates
│   │       ├── application.properties        # Local development config (in-memory H2)
│   │       └── application-rahti.properties  # Rahti cloud deployment profile (PostgreSQL)
│   └── test/
│       └── java/com/DevElite/Quiz/
│           └── QuizApplicationTests.java     # MockMvc and JPA integration tests
├── frontend/                                 # Student dashboard (React + TypeScript + Vite)
│   ├── src/
│   │   ├── components/                       # Shared UI: Layout (header + nav), PageStates, QuizCard, QuizList
│   │   ├── pages/                            # Routed pages (QuizListPage, CategoryListPage, CategoryQuizListPage, NotFoundPage)
│   │   ├── services/                         # Backend calls: api.ts (base URL, errors), quizService, categoryService
│   │   ├── App.tsx                           # react-router-dom route table
│   │   ├── types.ts                          # TypeScript models matching the REST JSON (Quiz, Category)
│   │   └── main.tsx                          # React DOM entry point & TanStack QueryClientProvider
│   ├── package.json                          # Frontend dependencies and scripts
│   └── vite.config.ts                        # Vite build configuration
├── Dockerfile                                # Multi-stage container build (Java 25)
└── pom.xml                                   # Maven project build & dependencies
```

The domain hierarchy is `Category → Quiz → Question → AnswerOption`, with an optional category per quiz. MVC controllers render HTML; the REST controller returns JSON. Category quizzes, quiz questions, and question answer options use `@JsonIgnore` to prevent recursive JSON.

Category persistence is available through `CategoryRepository` (standard CRUD and exact-name lookup). `Category` has an identity-generated `id`, required non-null `name`, optional `description`, and an inverse quiz collection. `Quiz.category` owns the nullable `category_id` foreign key; existing quizzes remain uncategorized. Category relationships have no cascading deletion or orphan removal. Referencing quizzes must be explicitly detached before deleting a category. Students can read categories and published quizzes per category through `CategoryRestController` (`/api/categories`, `/api/categories/{id}`, `/api/categories/{id}/quizzes`). CategoryService provides validated persistence, reads, and `@Transactional` deletion with quiz detachment. Teachers can create categories at `/categories/add` (required name, optional description, maximum 255 characters each), browse categories at `/categories`, and delete categories via `/categories/delete/{id}` (with a confirmation prompt, detaching linked quizzes so they survive as uncategorized). Invalid submissions preserve entered values and show field errors; successful creation redirects to the list. Demo categories (Agile, Programming, Cloud & DevOps) are seeded only when the category repository is empty, independently of existing quizzes. Teachers can navigate between Quizzes and Categories, assign or clear a category in the quiz add/edit forms, and see the category (or Uncategorized) in the quiz list. Invalid category IDs redisplay the form with an error. Newly seeded demo quizzes are linked to their matching categories; existing quizzes are not reassigned.

## Data model

```mermaid
erDiagram
    CATEGORY ||--o{ QUIZ : "categorizes (1:N)"
    QUIZ ||--o{ QUESTION : "contains (1:N)"
    QUESTION ||--o{ ANSWER_OPTION : "contains (1:N)"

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
        Long quiz_id FK
    }

    ANSWER_OPTION {
        Long id PK
        String optionText
        Boolean isCorrect
        Long question_id FK
    }
```

- **`Category`**: `id` (auto-generated PK), `name` (required, non-null), `description` (optional). Has an inverse `@OneToMany` list of `Quiz` entities annotated with `@JsonIgnore` and **no** cascade delete or orphan removal — quizzes must be explicitly detached before deleting a category.
- **`Quiz`**: `id` (auto-generated PK), `name`, `description`, `courseCode`, `isPublished` (defaults to `false`), `createdAt` (defaults to current date), and an optional nullable `category` (`category_id` FK). Owns `@OneToMany` `questions` with `CascadeType.ALL`, `orphanRemoval = true`, and `@JsonIgnore`.
- **`Question`**: `id` (auto-generated PK), `questionText`, `difficulty` (`"Easy"`, `"Normal"`, or `"Hard"`, defaulting to `"Normal"`), and parent `quiz` (`quiz_id` FK with `@OnDelete(CASCADE)`). Owns `@OneToMany` `answerOptions` with `CascadeType.ALL`, `orphanRemoval = true`, and `@JsonIgnore`.
- **`AnswerOption`**: `id` (auto-generated PK), `optionText`, `isCorrect` (defaults to `false`), and parent `question` (`question_id` FK with `@OnDelete(CASCADE)`).

> Note: An `Answer` entity (`ANSWER_OPTION ||--o{ ANSWER`) is planned for Sprint 2 (Task 11.3) and will be added to this diagram once implemented.

## Run locally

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
| Student dashboard | http://localhost:5173/ |
| H2 console | http://localhost:8080/h2-console |

### Run the Student Frontend locally

To run the React/Vite student dashboard:

```bash
cd frontend
npm install
npm run dev
```

The frontend will be available at [http://localhost:5173/](http://localhost:5173/) and connects to the backend at `http://localhost:8080`. Pages: `/` (published quizzes), `/categories` (all categories), and `/categories/:id/quizzes` (published quizzes in a category). Because the dashboard uses client-side routing, a static host must rewrite unknown paths to `/index.html` (on Render: rewrite `/*` → `/index.html`).

Use these credentials in the H2 console:

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: leave blank

Local data is lost when the application stops. To use another HTTP port, run `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` and adjust the URLs accordingly.

## Teacher dashboard routes

Category creation: `GET /categories/add` displays the form; `POST /categories/add` validates and saves. `GET /categories` displays the basic category list.

| Method | Path | Purpose |
|---|---|---|
| GET | `/` or `/quizzes` | List quizzes |
| GET / POST | `/quizzes/add` | Display / submit quiz creation form |
| GET / POST | `/quizzes/edit/{id}` | Display / submit quiz edit form |
| GET | `/quizzes/delete/{id}` | Delete a quiz and its children |
| GET | `/quizzes/{quizId}/questions` | List a quiz's questions |
| GET | `/questions/{questionId}/options` | List answer options |
| GET / POST | `/questions/{questionId}/options/add` | Display / submit answer option form |
| GET | `/options/delete/{id}` | Delete an answer option |
| GET | `/categories` | List categories |
| GET / POST | `/categories/add` | Display / submit category creation form |
| GET | `/categories/delete/{id}` | Detach linked quizzes and delete a category |

## REST API

The REST API documentation is available through Swagger UI.

[Swagger API Documentation](https://quiz-software-soft-dev-proj.2.rahtiapp.fi/swagger-ui/index.html)

| Method | Path | Behavior |
|---|---|---|
| GET | `/api/quizzes` | Return only published quizzes (CORS enabled: `@CrossOrigin(origins = "*")`) |
| POST | `/api/quizzes` | (Temporarily commented out) Save a quiz and return it with HTTP 201 |
| GET | `/api/categories` | Return all categories as `{id, name, description}` (CORS enabled) |
| GET | `/api/categories/{id}` | Return one category, or `404 Not Found` |
| GET | `/api/categories/{id}/quizzes` | Return only published quizzes in one category, or `404 Not Found` |

List published quizzes:

```bash
curl http://localhost:8080/api/quizzes
```

`GET /api/quizzes` filters out unpublished draft quizzes, exposing only published assessments to the student dashboard. Cross-origin requests from the React frontend are allowed. Each quiz includes its `category` as a flat object (`id`, `name`, `description`) or `null` when uncategorized; the student quiz cards show it as a badge.

## Tests and packaging

On macOS/Linux:

```bash
./mvnw test
./mvnw clean package
java -jar target/Quiz-0.0.1-SNAPSHOT.jar
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
java -jar target/Quiz-0.0.1-SNAPSHOT.jar
```

The existing integration suite covers application startup, quiz persistence and deletion, entity relationships and cascade deletion, repository queries, and quiz dashboard routes.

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

**Deployment preparation remains incomplete:** `pom.xml` does not yet include the PostgreSQL JDBC driver required by this profile. The profile also inherits the enabled H2 console setting from the default configuration. Review these settings before production deployment. Hibernate is configured with `ddl-auto=update`. The deployed app is available at [Quizzer on Rahti](https://quiz-software-soft-dev-proj.2.rahtiapp.fi/).

## Retrospectives

- **Sprint 1 Retrospective (Mad / Sad / Glad):** [Flinga board](https://edu.flinga.fi/s/ETS4JQN)

## Team and project documentation

- [Samir B K](https://github.com/Samir-BK)
- [Prastab Parajuli](https://github.com/Prastab-Parajuli)
- [Toluwalase Ayoola](https://github.com/A2p3kt)
- [Sakibul Islam](https://github.com/sakibul2024)

[Team backlog and sprint board](https://github.com/orgs/Team-DevElite/projects/1)

- [AGENT.md](./AGENT.md): contributor workflow and architectural guidelines.
- [PROJECT_SPEC.md](./PROJECT_SPEC.md): product backlog and intended design.
- [PLAN.md](./PLAN.md): sprint tasks and implementation roadmap.
