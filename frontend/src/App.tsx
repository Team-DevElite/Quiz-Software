
import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout.tsx';
import { QuizListPage } from './pages/QuizListPage.tsx';
import { CategoryListPage } from './pages/CategoryListPage.tsx';
import { CategoryQuizListPage } from './pages/CategoryQuizListPage.tsx';
import { NotFoundPage } from './pages/NotFoundPage.tsx';
import './App.css';
import { QuizDetailPage } from './pages/QuizDetailPage.tsx';
import { QuizResultsPage } from './pages/QuizResultsPage.tsx';
import { ReviewPage } from './pages/ReviewPage.tsx';

/**
 * Student dashboard routes.
 */
export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<QuizListPage />} />
          <Route path="quizzes/:id" element={<QuizDetailPage />} />
          <Route path="quizzes/:id/results" element={<QuizResultsPage />} />
          <Route path="quizzes/:id/review" element={<ReviewPage />} />
          <Route path="categories" element={<CategoryListPage />} />
          <Route path="categories/:id/quizzes" element={<CategoryQuizListPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
