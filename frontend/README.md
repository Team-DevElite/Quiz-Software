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
| `/quizzes/:id` | `QuizDetailPage` | Quiz player (Easy → Normal → Hard), immediate answer feedback, progress bar, score summary, and student reviews (`#quiz-reviews`) with inline editing |
| `/quizzes/:id/results` | `QuizResultsPage` | Aggregate per-question answer statistics |
| `/quizzes/:id/review` | `ReviewPage` | Submit a quiz review (nickname, 1–5 rating, written comment) |
| `/categories` | `CategoryListPage` | Browse quiz categories |
| `/categories/:id/quizzes` | `CategoryQuizListPage` | Published quizzes belonging to a specific category |
| `*` | `NotFoundPage` | Fallback page for unmatched routes |

## Hosting Note

Because this app uses client-side routing (`BrowserRouter`), static hosts (such as Render) must rewrite all paths `/*` to `/index.html`.
