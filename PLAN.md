# PLAN.md — Active Sprint Backlog & Execution Roadmap

## 🛑 Strict Working Agreement (The Approval Gate)
1. **Never write or modify code without checking `PLAN.md` first.**
2. **Execute exactly ONE task at a time.**
3. **After completing a task**:
   - Update this file, checking off the task (`[x]`).
   - Summarize the changes and verify compilation/tests.
   - **WAIT for explicit user approval before moving to the next task.**
4. **Keep markdown documentation in sync with all architectural decisions.**

---

## Sprint 1 Overview (Completed)
- **Deadline**: Tuesday 17.11. at 23:59
- **Goal**: Deliver full Teacher Dashboard (CRUD for Quizzes, Questions, and Answer Options), Student Dashboard (React SPA + REST API), and prepare for Rahti deployment & Sprint Review.

---

## Milestone 1: Environment, Dependencies & Build Foundation
- [x] **Task 1.1**: Initialize Git repository and add `.gitignore` for Java/Maven/VS Code.
- [x] **Task 1.2**: Configure in-memory H2 database and H2 console in `application.properties`.
- [x] **Task 1.3**: Resolve `pom.xml` build configuration (Set Spring Boot parent to `3.4.2` initially (current parent: `3.4.13`), replace invalid `spring-boot-starter-webmvc` with `spring-boot-starter-web`, add standard `spring-boot-starter-test`).
- [x] **Task 1.4**: Verify build environment & Maven wrapper configuration (Synchronized `distributionUrl` in `maven-wrapper.properties` with Maven 3.9.16 and verified starter configuration).

---

## Milestone 2: Domain Model, Service & Entity Relationships
- [x] **Task 2.1**: Create baseline `Quiz` JPA entity and `QuizRepository`.
- [x] **Task 2.2**: Implement `AddQuizService` (`service/AddQuizService.java`) and baseline test in `QuizApplicationTests.java`. *(Completed in commit `8924868` & `549bc90`)*
- [x] **Task 2.3**: Enhance `Quiz` entity with `createdAt` timestamp, proper camelCase `courseCode`, default `isPublished = false`, and bidirectional relationship to `Question`.
- [x] **Task 2.4**: Create `Question` JPA entity with fields (`id`, `questionText`, `difficulty` defaulting to `"Normal"`), `@ManyToOne` relationship to `Quiz`, and bidirectional relationship to `AnswerOption`.
- [x] **Task 2.5**: Create `AnswerOption` JPA entity with fields (`id`, `optionText`, `isCorrect` defaulting to `false`), and `@ManyToOne` relationship to `Question`.
- [x] **Task 2.6**: Configure `@JsonIgnore` on `@OneToMany` collections (`Quiz.questions`, `Question.answerOptions`) and establish `CascadeType.ALL` with `orphanRemoval = true`.
- [x] **Task 2.7**: Create `QuestionRepository` and `AnswerOptionRepository` interfaces and add query methods (e.g., `findByIsPublishedTrue()`, `findByQuizId()`, `findByQuestionId()`).

---

## Milestone 3: Teacher Dashboard — Quiz Management (US1, US2, US3, US4)
> *Note: Teacher dashboard uses server-rendered Thymeleaf HTML templates (separate from the `/api` REST endpoints).*
- [x] **Task 3.1**: Create `QuizController` (`web/QuizController.java`) and implement `GET /` and `GET /quizzes` to list all quizzes with `createdAt` date and action links (`quizzes.html`).
- [x] **Task 3.2**: Implement `GET /quizzes/add` and `POST /quizzes/add` with form validation, setting `createdAt = LocalDate.now()`, delegating to `QuizService`, and saving to database (`add-quiz.html`).
- [x] **Task 3.3**: Refactor `AddQuizService` to `QuizService` with full CRUD methods, and implement `GET /quizzes/edit/{id}` and `POST /quizzes/edit/{id}` (`edit-quiz.html`).
- [x] **Task 3.4**: Implement `GET /quizzes/delete/{id}` in `QuizController` to cascade delete a quiz and redirect to `/quizzes`.
- [x] **Task 3.5**: Add styling, responsive tables, badge indicators, and navigation breadcrumbs across all quiz templates.

---

## Milestone 4: Teacher Dashboard — Question Management (US5, US6, US7)
> *Note: Free up `QuestionController.java` to serve HTML views for question management.*
- [x] **Task 4.1**: Implement `GET /quizzes/{quizId}/questions` in `QuestionController` to display all questions for a specific quiz (`questions.html`). *(Completed in commit `446de28` & `3480649`)*
- [x] **Task 4.2**: Implement `GET /quizzes/{quizId}/questions/add` and `POST /quizzes/{quizId}/questions/add` to create and associate questions to a quiz (`add-question.html`).
- [x] **Task 4.3**: Implement `GET /questions/delete/{id}` in `QuestionController` to cascade delete a question and its answer options, redirecting to the quiz questions list.

---

## Milestone 5: Teacher Dashboard — Answer Option Management (US8, US9, US10)
- [x] **Task 5.1**: Create `AnswerOptionController` and implement `GET /questions/{questionId}/options` to display answer options with correctness indicators (`options.html`). *(Completed in commit `85a62d3`)*
- [x] **Task 5.2**: Implement `GET /questions/{questionId}/options/add` and `POST /questions/{questionId}/options/add` to add options to a question (`add-option.html`). *(Completed in commit `85a62d3`)*
- [x] **Task 5.3**: Implement `GET /options/edit/{id}` and `POST /options/edit/{id}` to update option text and correctness status (`edit-option.html`).
- [x] **Task 5.4**: Implement `GET /options/delete/{id}` to delete an answer option and return to the options view. *(Completed in commit `85a62d3`)*

---

## Milestone 6: Student Dashboard REST API & CORS (Exercise 20)
- [x] **Task 6.1**: Realign REST endpoints: Create `QuizRestController` under `com.DevElite.Quiz.web` (migrating the existing `/api/quizzes` endpoints out of `QuestionController`). *(Completed in commit `446de28` & `3480649`)*
- [x] **Task 6.2**: Update `GET /api/quizzes` to return only published quizzes (`quizRepository.findByIsPublishedTrue()`).
- [x] **Task 6.3**: Add `@CrossOrigin(origins = "*")` to `QuizRestController` to permit cross-origin requests from the student frontend.
- [x] **Task 6.4**: Write integration tests using `MockMvc` to verify only published quizzes are returned and JSON serialization does not cycle.

---

## Milestone 7: Student Dashboard Frontend Application (Exercise 19 & 21)
- [x] **Task 7.1**: Initialize a Vite + React student frontend project. *(Completed in `frontend/` directory)*
- [x] **Task 7.2**: Implement published quiz listing view in React fetching data from `http://localhost:8080/api/quizzes`.
- [x] **Task 7.3**: Add error handling, loading states, and basic styling.
- [x] **Task 7.4**: Fix frontend CI `react-hooks/set-state-in-effect` failure: reset loading/error in refresh button handlers, fetch asynchronously in the effect, and abort stale requests during cleanup. Verified with `npm run lint` and `npm run build`.

---

## Milestone 8: Documentation, Verification, Seed Data & Release (Exercises 22, 23, 24, 25)
- [x] **Task 8.1**: Create database seeder (`CommandLineRunner`) with realistic demo data (Scrum framework, Java fundamentals quizzes with questions and answers) with empty repository check. *(Completed in `QuizApplication.java`)*
- [x] **Task 8.2**: Verify and refine Developer Guide in `README.md` (exact command line instructions, port information, H2 credentials). Updated to reflect current routes, feature status, build version, and container/Rahti configuration. Documentation checked against source; `git diff --check` passed.
- [x] **Task 8.4**: Prepare GitHub Release notes (`sprint1` tag) and Sprint Review presentation demo guide. *(Completed in `RELEASE_NOTES.md`)*

---

## Sprint 2 Overview (Completed — Released as `sprint2`)
- **Deadline**: Tuesday 1.12. at 23:59
- **Goal**: Deliver Teacher Category Management, full Student REST API with DTO validation and Swagger/OpenAPI documentation, multi-page Student Dashboard (quiz taking with feedback, results summary, category browsing), updated documentation (`Data model`, `REST API`, `Developer guide`, `Retrospectives`), and Sprint 2 production deployment & release (`sprint2`).
- **Outcome**: Completed and published as GitHub Release `sprint2` (`18818be`; quiz player redesign merged to `main` in `c1d02ea`), with all 31 Sprint 2 issues closed.

---

## Milestone 9: Sprint 2 Setup, Retrospective & Backend Prerequisites (Ex 1–4, 9)
- [x] **Task 9.1** *(Ex 1–2)*: Conduct Sprint 1 Mad/Sad/Glad Retrospective on Flinga, rotate Scrum Master, and add `## Retrospectives` with the Flinga link to `README.md`.
  - Added `## Retrospectives` to `README.md` with the Sprint 1 Flinga link (`https://edu.flinga.fi/s/ETS4JQN`).
- [x] **Task 9.2** *(Ex 3–4)*: Close Sprint 1 GitHub issues/stories, create the `Sprint 2` milestone and `user story` / `backend` / `frontend` labels, and create Sprint 2 backlog issues.
  - Confirmed all Sprint 1 issues are closed; Sprint 2 stories/issues (e.g. stories `#21`–`#26`, issues `#38`–`#47`) tracked on GitHub.
- [x] **Task 9.3**: Add `spring-boot-starter-validation` to `pom.xml` and set `server.error.include-message=always` in `application.properties` and `application-rahti.properties`.
  - Added `spring-boot-starter-validation` to `pom.xml` and `server.error.include-message=always` to both `application.properties` and `application-rahti.properties`.
- [x] **Task 9.4** *(Ex 9)*: Add `## Data model` (Mermaid `erDiagram` + entity/attribute/relationship prose) to `README.md` and keep it updated as new entities are added.
  - README data model now covers `Category`, `Quiz`, `Question`, `AnswerOption`, and `Answer`, including nullable foreign keys, answer timestamps, and cascade deletion.

---

## Milestone 10: Teacher Dashboard — Category Management (S2-US1, S2-US2, S2-US3, S2-US4 / Ex 5–8)
- [x] **Task 10.1a** *(Ex 5, user-requested entity/repository scope)*: Create `Category` JPA entity (`id`, `name`, `description`, `@JsonIgnore @OneToMany quizzes`) and `CategoryRepository`, including the nullable owning `Quiz.category` mapping required by `mappedBy`. Add repository and serialization verification.
- [x] **Task 10.1b** *(Ex 5)*: Create `CategoryService`.
- [x] **Task 10.2** *(Ex 5)*: Create `CategoryController` with `GET /categories/add` and `POST /categories/add`, `add-category.html`, update `QuizApplication.java` seeder with categories, and add integration tests.
  - Verification for Tasks 10.1b/10.2: Java 21 `./mvnw test` passed (21 tests); includes invalid input, creation field binding, service persistence, and repeat seeding.
- [x] **Task 10.3** *(Ex 6)*: Implement `GET /categories` in `CategoryController`, create `categories.html`, add Quizzes/Categories navigation links in `quizzes.html` and `categories.html`, and add `MockMvc` tests.
  - Basic category list (`GET /categories`, `categories.html`) and list integration coverage completed with Task 10.2, as approved for a working post-save redirect. Quizzes/Categories navigation is now implemented on both list pages.
- [x] **Task 10.4** *(Ex 7)*: Nullable `@ManyToOne Category category` mapping completed in Task 10.1a; update `QuizService.updateQuiz()` to persist category changes, expose `categories` in `QuizController` add/edit forms, add `<select>` dropdown in `add-quiz.html` and `edit-quiz.html`, show Category column in `quizzes.html`, link seeded quizzes to categories, and add integration tests.
  - Verification for Tasks 10.3/10.4: Java 21 `./mvnw test` passed (25 tests). Added navigation/list, form options and preselection, assignment/reassignment/clearing, invalid category IDs, empty list, and repeat seed assignment coverage. Existing quizzes are not reassigned by the seeder.
- [x] **Task 10.5** *(Ex 8)*: Add `findByCategoryId` to `QuizRepository`, implement `@Transactional deleteCategory` detaching quizzes (`quiz.setCategory(null)`) before deletion, add `GET /categories/delete/{id}` in `CategoryController`, add Delete button with confirmation in `categories.html`, and add tests verifying quizzes survive category deletion.
  - Verification for Task 10.5: Java 21 `./mvnw test` passed (30 tests). Verified delete button and confirmation dialog rendering, `QuizRepository.findByCategoryId`, transactional detachment of published and draft quizzes before category deletion, preservation of unrelated categories, and safe redirect on missing IDs.

---

## Milestone 11: Student REST API — Quizzes, Questions, Answers & Results (Ex 10–13)
- [x] **Task 11.1** *(Ex 10)*: Implement `GET /api/quizzes/{id}` using `QuizDto`; missing and unpublished quizzes return `404`. Covered by `QuizDetailRestTests` and local HTTP checks, including invalid IDs (`400`).
- [x] **Task 11.2** *(Ex 11)*: Implement `GET /api/quizzes/{id}/questions` using `QuestionDto` and nested `AnswerOptionDto`, ordered Easy → Normal → Hard (other values last). Option correctness is excluded. Missing/unpublished quizzes return `404`; invalid IDs return `400`. DTO mapping keeps entity `@JsonIgnore` annotations intact. Verified through backend tests and local HTTP/schema checks.
- [x] **Task 11.3** *(Ex 12)*: Implement `Answer`, `AnswerRepository`, validated `CreateAnswerDto`, `AnswerResponseDto`, `AnswerService`, and `POST /api/answers`. Submissions return `201` with correctness feedback; missing/null/invalid input returns `400`, missing options `404`, and unpublished quizzes `403`. Answer references use database cascade deletion. Covered by `AnswerRestControllerTests` and local HTTP checks.
- [x] **Task 11.4** *(Ex 13)*: Implement `QuestionResultDto`, repository lookup of quiz submissions, and aggregation in `QuizRestController` for `GET /api/quizzes/{id}/results`. Returns per-question total/correct/wrong counts, including zeros for unanswered questions and an empty array for quizzes without questions. Missing/unpublished quizzes return `404`; invalid IDs return `400`. Verified with `QuizResultsRestTests` and local HTTP/schema checks.

---

## Milestone 12: Student REST API — Categories & Swagger Documentation (Ex 14–17)
- [x] **Task 12.1** *(Ex 14–15, issue #45)*: Create `CategoryRestController` (`@RequestMapping("/api/categories")`, `@CrossOrigin(origins = "*")`) with `GET /api/categories` and `GET /api/categories/{id}` (`404 Not Found` if missing) + `MockMvc` tests.
- [x] **Task 12.2** *(Ex 16, story #26)*: Add `findByCategoryIdAndIsPublishedTrue(Long categoryId)` to `QuizRepository` and implement `GET /api/categories/{id}/quizzes` returning only published quizzes of the category (`404 Not Found` if category missing) + `MockMvc` tests (`CategoryQuizzesRestTests`). *(Implemented in commit `48ee4d9`)*
- [x] **Task 12.3** *(Ex 17, implementation and local API verification)*: Add SpringDoc OpenAPI `2.8.15`, annotate all eight REST operations with tags, summaries, success/error responses, explicit array schemas, and the documentation-only `SpringErrorResponse` schema. Preserve the Rahti Swagger link in README. Local HTTP responses and generated `/v3/api-docs` were checked against actual JSON.
- [x] **Task 12.3a** *(Ex 17, manual verification)*: Open `/swagger-ui/index.html` in a browser and exercise all endpoints and applicable 400/403/404 scenarios through Swagger UI. *(Verified locally and in production for the `sprint2` release.)*

---

## ♻️ Shared Student Frontend Foundation — reuse, don't rebuild (issues #45–#47 & TanStack Query migration)
The shared routing and API infrastructure are implemented; reuse them for any remaining work:
- **Routing**: `frontend/src/App.tsx` registers `/` → `QuizListPage`, `/quizzes/:id` → `QuizDetailPage`, `/quizzes/:id/results` → `QuizResultsPage`, `/quizzes/:id/review` → `ReviewPage`, `/categories` → `CategoryListPage`, and `/categories/:id/quizzes` → `CategoryQuizListPage`; unmatched paths render `NotFoundPage`.
- **Navigation & Shared UI**: `Layout.tsx` provides shared Quizzes/Categories navigation; `PageStates.tsx` supplies loading/error/empty states; `QuizList.tsx` / `QuizCard.tsx` provide quiz cards with **See Reviews**, **Results**, and **Take Quiz** links; `QuestionCard.tsx` and `QuizReviews.tsx` handle per-question answering and quiz review display with inline review editing.
- **API calls**: `api.ts` provides `BACKEND_URL`, `getJson`, `postJson`, `putJson`, `deleteJson`, and `ApiError`. `quizService.ts` provides published/category quiz lists, quiz details/questions, and results. `categoryService.ts` reads categories; `answerService.ts` submits answers; `reviewService.ts` lists, submits, updates and deletes quiz reviews.
- **Data fetching and caching**: `main.tsx` provides a shared TanStack Query client, skips retries on 4xx responses, and retries transient failures once. Reads use route-specific query keys and abort signals; mutations use `useMutation` and update/invalidate affected query caches (`['quiz', quizId, 'results']` on answer submission, `['quiz', quizId, 'reviews']` on review submission, inline review edits and deletion).
- **Types**: `types.ts` defines `Category`, `Quiz`, `QuizDetail`, `QuizQuestion`, `AnswerOption`, and `QuestionResult`. `AnswerResponse` is defined in `answerService.ts`; `CreateReviewRequest`, `UpdateReviewRequest`, and `ReviewResponse` are defined in `reviewService.ts`.
- **Deployment**: Static hosting requires the Render SPA rewrite `/* → /index.html` (verified for Sprint 2 on Render).

---

## Milestone 13: Student Frontend — Navigation, Quizzes, Answering & Results (S2-US5, S2-US6, S2-US7, S2-US8 / Ex 18–21)
- [x] **Task 13.1** *(Ex 18, implemented navigation)*: Install React Router, extract shared API services, add Quizzes/Categories navigation, display quiz categories, wire Take Quiz navigation from both the main and category quiz lists, and add Results links to quiz cards. Source reviewed; frontend lint and production build passed.
- [x] **Task 13.1a** *(Ex 18, remaining acceptance detail)*: The quiz title on each card links to `/quizzes/:id`. Title, Take Quiz and Results are now router `Link`s carrying back-link state (the placeholder `alert` fallback in `QuizCard` was removed).
- [x] **Task 13.2** *(Ex 19)*: Implement `QuizDetailPage.tsx` at `/quizzes/:id`, `QuizDetail`/`QuizQuestion`/`AnswerOption` types, `getQuizById` and `getQuizQuestions`. Display quiz metadata, ordered questions/options, loading/error/empty states, invalid-ID handling, retry controls, and back navigation. HTTP 404 responses use the generic error state. Source reviewed; frontend lint/build and backend question-ordering/visibility checks passed.
- [x] **Task 13.3** *(Ex 20, core answer submission)*: Implement shared `postJson`, `AnswerResponse` and `submitAnswer` in `answerService.ts`, radio selection and per-question Submit buttons in `QuizDetailPage.tsx` using `useMutation`. Show inline “Correct answer!” / “Incorrect answer.” feedback and submission errors. Frontend lint/build and backend correct/incorrect submission checks passed.
- [x] **Task 13.3a** *(remaining cache integration)*: Explicitly invalidate `['quiz', quizId, 'results']` after a successful submission (done in `QuizDetailPage.handleAnswered`).
- [x] **Task 13.3c** *(quiz-taking UI redesign)*: Style the quiz player (`QuestionCard`, hero header, difficulty badges), lock options after submission and reveal the correct one (`AnswerResponseDto.correctAnswerOptionId`), add visible disabled-button states, a sticky progress bar and an end-of-quiz score summary, and show course/category badges, formatted date, question count and a context-aware back link (`QuizDto.category`, router state). Per-question mutations no longer block each other. Submitted answers persist per quiz in `localStorage` (`quizzer:answers:{quizId}`) so a refresh keeps answered questions locked; "Start over" / "Retake quiz" clear them. Backend tests (46), frontend lint/build, and headless-Chromium screenshots (light, dark, mobile) passed.
- [x] **Task 13.3b** *(manual acceptance review)*: Verify the inline feedback and disabled resubmission behavior in a browser against the exercise’s requested feedback behavior. *(Completed with the redesigned inline quiz player in `910b3ec` / `c1d02ea`.)*
- [x] **Task 13.4** *(Ex 21)*: Implement `QuestionResult`, `getQuizResults`, and `QuizResultsPage.tsx` at `/quizzes/:id/results`. Display total questions/submissions, per-question text/difficulty, correct/wrong/total counts, percentages guarded against zero submissions, empty states, generic API error/retry states, and back navigation. Correct desktop CSS scope while retaining responsive overrides. Frontend lint/build, CSS parsing/scope checks, and backend results checks passed.
- [x] **Task 13.5** *(manual frontend verification)*: Test navigation from both quiz lists, answering and opening results, invalid/missing/unpublished quiz handling, loading/error/retry/empty states, and desktop/mobile layouts in a browser. *(Verified for the `sprint2` release and `c1d02ea` quiz player redesign.)*

---

## Milestone 14: Student Frontend — Category Browsing (S2-US9, S2-US10 / Ex 22–23)
- [x] **Task 14.1** *(Ex 22, issues #46/#47)*: Create `CategoryListPage.tsx` (`/categories`) using `useQuery` (`['categories']`) to list all categories with descriptions and clickable category names linking to `/categories/:id/quizzes`, with loading/error/empty states.
- [x] **Task 14.2** *(Ex 23, story #26)*: Create `CategoryQuizListPage.tsx` registered at `categories/:id/quizzes` in `App.tsx` using `useQuery` with `getCategory(id, signal)` and `getQuizzesByCategory(id, signal)`, `ApiError.status === 404` handling, and `PageStates.tsx`, displaying category name/description, back navigation, and published quizzes in that category reusing `QuizList`/`QuizCard`. *(Implemented in commits `48ee4d9` & `e09d260`)*

---

## Milestone 15: Production Deployment, Developer Guide, Release & Sprint Review (Ex 24–27)
- [x] **Task 15.1** *(Ex 24)*: Deploy Sprint 2 backend to Rahti and frontend to Render (with SPA rewrite `/* -> /index.html`), test answering quizzes & viewing results in production, and verify live URL in `README.md`. *(Deployed and verified in `sprint2` release.)*
- [x] **Task 15.2** *(Ex 25)*: Restructure `README.md` local backend/frontend instructions into `## Developer guide` with `### Backend` and `### Frontend`, while preserving production links and accurate commands/configuration. *(Completed alongside Sprint 3 documentation audit.)*
- [x] **Task 15.3** *(Ex 26–27)*: Push all work to `main`, create GitHub Release tag `sprint2` titled `"Sprint 2"`, verify realistic demo data, and complete Sprint 2 Review. *(Published as GitHub Release `sprint2` from `18818be`; `main` synced through `c1d02ea`.)*

---

## Sprint 3 Overview (Active)
- **GitHub Milestone**: `Sprint 3` (all four review stories implemented in the current repository; deployment/release pending)
  - `#48` *(Implemented, `@Prastab-Parajuli`)*: As a student, I want to review a quiz so that I can share my thoughts about the quiz with others.
  - `#49` *(Implemented, `@Samir-BK`)*: As a student, I want to see the reviews of a quiz so that I can learn what others think about the quiz.
  - `#50` *(Implemented, `@sakibul2024`)*: As a student, I want to delete a review so that I can get rid of reviews I don’t need.
  - `#51` *(Implemented, `@A2p3kt`)*: As a student, I want to edit a review so that I can change its information.

---

## Milestone 16: Student Quiz Reviews — Add & View (Issues #48 & #49 — Completed)
- [x] **Task 16.1** *(Issue #48 — `@Prastab-Parajuli`)*: Add `Review` entity/`ReviewRepository`, validated `CreateReviewDto` (nickname, rating, comment)/`ReviewResponseDto`, `ReviewService` and `ReviewRestController` (`POST /api/quizzes/{quizId}/reviews`: 201 / 400 / 404 for missing or unpublished quizzes), plus `reviewService.ts` and `ReviewPage` at `/quizzes/:id/review` (nickname, 1–5 labeled rating, review; linked from `QuizDetailPage`). Covered by `ReviewRestControllerTests`.
- [x] **Task 16.2** *(Issue #49 — `@Samir-BK`)*: Let students read reviews on the quiz detail page through `GET /api/quizzes/{quizId}/reviews` (published-only, newest first with ID desc tie-breaker), `QuizReviews` component with loading/error/empty states, cache refresh after submission, REST regression tests, and OpenAPI/Swagger annotations.
- [x] **Task 16.3**: Add a "See Reviews" button to shared quiz cards (`QuizCard`), linking directly to `#quiz-reviews` from both main and category quiz lists; allow card actions to wrap on narrow screens.
- [x] **Task 16.4**: Fix See Reviews scroll positioning by waiting for question and review loading to settle before scrolling, with space above the target heading.

---

## Milestone 17: Student Quiz Reviews — Edit Review (Issue #51 — Assigned to `@A2p3kt`)
> Issue `#50` deletion is implemented and regression-tested; the tasks below preserve the edit implementation history.
- [x] **Task 17.0**: Audit repository health (`./mvnw test`, frontend `lint`/`build`), fix Mermaid diagrams (`AGENT.md`, `PROJECT_SPEC.md`, `README.md`), synchronize Sprint 2/3 documentation (`AGENT.md`, `README.md`, `PROJECT_SPEC.md`, `PLAN.md`, `RELEASE_NOTES.md`, `frontend/README.md`), and prepare atomic tasks for Issue `#51`.
- [x] **Task 17.1** *(Backend — Update Review REST Endpoint & Tests)*: Add validated update support (`UpdateReviewDto`, `ReviewRepository.findByIdAndQuizId`, `ReviewService.updateReview`, and `PUT /api/quizzes/{quizId}/reviews/{reviewId}` in `ReviewRestController`) enforcing published-quiz visibility and quiz ownership, preserving `createdAt`, with OpenAPI annotations and 5 new `MockMvc` tests in `ReviewRestControllerTests`. *(Verified with `./mvnw test`: 64 tests passed, including 18 in `ReviewRestControllerTests`.)*
- [x] **Task 17.2** *(Frontend — Inline Edit Review UI & Cache Invalidation)*: Add `putJson` in `frontend/src/services/api.ts` and `updateReview` in `reviewService.ts`, implement inline editing on each review card in `QuizReviews.tsx` with pre-populated nickname, 1–5 rating, and comment, validation, cancel/save controls, loading/error states, and immediate `['quiz', quizId, 'reviews']` cache update + invalidation. *(Verified with `npm --prefix frontend run lint` and `npm --prefix frontend run build`.)*
- [x] **Task 17.3** *(Documentation Synchronization & Final Verification)*: Update `README.md`, `PROJECT_SPEC.md`, `AGENT.md`, `frontend/README.md`, and `PLAN.md` to document `PUT /api/quizzes/{quizId}/reviews/{reviewId}` and inline review editing, and run full backend, frontend, and Mermaid/markdown verification.

---

## Sprint 3 final documentation and release preparation

- [x] Review create/list/edit/delete functionality, one-decimal average/count and integer-only validation implemented (Phase 1).
- [x] Dedicated H2 isolation, cleanup/rollback and required Exercise 9–13 coverage implemented (Phase 2).
- [x] Developer guide testing instructions, MIT license approved for Team DevElite, twelve-operation API table and synchronized review/test documentation prepared (Phase 3).
- [ ] Verify and perform Sprint 3 production deployment (outside Phase 3).
- [ ] Create `sprint3` tag and publish Sprint 3 release after approval (outside Phase 3; notes are prepared only).

## Verified local checks

- [x] **Sprint 3 final requirements — Phase 3 (10 December 2026)**: Developer guide testing instructions, owner-approved MIT license (2026 Team DevElite), synchronized six project documents and prepared-only Sprint 3 release notes. Verified all twelve generated student REST operations, DELETE 204/no content plus 400/404, and review request schemas using two new regression tests. `./mvnw test`: **77 passed**, zero failures/errors/skips using permanent isolated H2. All four Mermaid diagrams parsed; all 16 relative links/anchors resolved; 12 of 13 external README links responded 200, with the project board requiring manual access verification after an unauthenticated 404. `git diff --check` passed. No deployment, tag or release created.

- [x] **Sprint 3 final requirements — Phase 2 (10 December 2026)**: Add dedicated H2 test properties, shared high-priority datasource/profile guards, transactional rollback and child-first cleanup across all test classes. Reorganize/strengthen the ten required Exercise 10–12 methods, explicitly fixture seeder tests, and preserve category/results/review coverage. Two plain `./mvnw test` runs passed **75/75**, without audit profiles or database overrides; a conflicting-runtime-environment isolation probe passed **1/1**. `git diff --check` passed. No production/frontend changes or later-phase work.

- [x] **Sprint 3 final requirements — Phase 1 (10 December 2026)**: Derive review count and one-decimal average from the existing React Query list (including zero reviews), enforce integer JSON ratings specifically on review create/update DTOs, and add fractional-rating and review-delete regression tests. Full backend suite: **70 passed**, using explicit isolated in-memory H2 overrides and a sanitized environment. Frontend lint/build passed; six automated component-rendering checks covered empty/create/edit/delete cache states and rounding. Mutation invalidation wiring verified by code inspection; no browser interaction test performed. Later phases remain out of scope.

- [x] Backend `./mvnw test`: **64 tests passed, zero failures/errors** (verified 8 December 2026, including 18 tests in `ReviewRestControllerTests`).
- [x] Frontend `npm --prefix frontend run lint` and `npm --prefix frontend run build`: passed cleanly (verified 8 December 2026).
- [x] Documentation & Mermaid audit: verified all 4 Mermaid diagrams (`AGENT.md` flowchart & classDiagram, `README.md` erDiagram, `PROJECT_SPEC.md` erDiagram) and synchronized Sprint 2/3 docs (`git diff --check` clean).
