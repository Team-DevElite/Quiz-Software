# Quizzer — Student Dashboard

React 19 + TypeScript + Vite single-page application for the **Quizzer** student portal. For full project architecture, backend setup, data model, and REST API documentation, see the root [README.md](../README.md).

## Tech Stack

- **UI & Bundler:** React 19, TypeScript, Vite
- **Routing:** `react-router-dom`
- **Data Fetching & Caching:** `@tanstack/react-query`
- **Linting:** ESLint (`eslint-plugin-react-hooks`, `typescript-eslint`)

## Local Development

```bash
npm install
npm run dev
```

The app runs at `http://localhost:5173/` and targets the backend defined by `VITE_BACKEND_URL`:

- `frontend/.env` — local default (`http://localhost:8080`)
- `frontend/.env.production` — production Rahti backend (`https://quiz-software-soft-dev-proj.2.rahtiapp.fi`)
- `frontend/.env.local` — optional local override (untracked; read at Vite startup/build time)

## Scripts

```bash
npm run dev      # Start Vite dev server
npm run lint     # Run ESLint across the frontend
npm run build    # Type-check (tsc -b) and build production bundle into dist/
npm run preview  # Preview the production build locally
```

## Routes

| Route | Component | Description |
|---|---|---|
| `/` | `QuizListPage` | Published quizzes with live search and **See Reviews**, **Results**, and **Take Quiz** links |
| `/quizzes/:id` | `QuizDetailPage` | Quiz player (Easy → Normal → Hard), immediate answer feedback, progress bar, score summary, and student reviews (`#quiz-reviews`) with count, one-decimal average, inline editing and confirmed deletion |
| `/quizzes/:id/results` | `QuizResultsPage` | Aggregate per-question answer statistics |
| `/quizzes/:id/review` | `ReviewPage` | Submit a quiz review (nickname, 1–5 rating, written comment) |
| `/categories` | `CategoryListPage` | Browse quiz categories |
| `/categories/:id/quizzes` | `CategoryQuizListPage` | Published quizzes belonging to a specific category |
| `*` | `NotFoundPage` | Fallback page for unmatched routes |

## Quiz reviews

Students can create reviews with a nickname (nonblank, max 50 characters), an integer rating from 1 to 5 and written comment (nonblank, max 1000 characters), then view, edit or delete reviews on the quiz page. The backend rejects fractional, missing, null and out-of-range ratings with 400. Review cards show nickname, rating, comment and creation date. The summary derives count and average from the existing review list, rounds to one decimal and shows 0 reviews / 0.0 when empty. Submission and deletion invalidate `['quiz', quizId, 'reviews']`; editing also replaces the cached review immediately before revalidation.

Backend integration testing uses a dedicated in-memory H2 database; see [Developer guide testing instructions](../README.md#tests-and-packaging). Frontend lint/build commands are listed above. Current repository features are not evidence of a Sprint 3 deployment or published release.

## Hosting Note

Because this app uses client-side routing (`BrowserRouter`), static hosts (such as Render) must rewrite all paths `/*` to `/index.html`.
