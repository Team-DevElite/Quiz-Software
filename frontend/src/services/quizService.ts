
import type {
  Quiz,
  QuizDetail,
  QuizQuestion,
  QuestionResult
} from '../types.ts';

import { getJson } from './api.ts';

/** GET /api/quizzes: published quizzes only. */
export function getPublishedQuizzes(signal?: AbortSignal): Promise<Quiz[]> {
  return getJson<Quiz[]>('/api/quizzes', signal);
}

/** GET /api/categories/{id}/quizzes: published quizzes of one category. */
export function getQuizzesByCategory(
  categoryId: number,
  signal?: AbortSignal,
): Promise<Quiz[]> {
  return getJson<Quiz[]>(`/api/categories/${categoryId}/quizzes`, signal);
}

/** GET /api/quizzes/{id}: details of one published quiz. */
export function getQuizById(
  id: number,
  signal?: AbortSignal,
): Promise<QuizDetail> {
  return getJson<QuizDetail>(`/api/quizzes/${id}`, signal);
}

/** GET /api/quizzes/{id}/questions: questions and student-visible options. */
export function getQuizQuestions(
  id: number,
  signal?: AbortSignal,
): Promise<QuizQuestion[]> {
  return getJson<QuizQuestion[]>(`/api/quizzes/${id}/questions`, signal);
}

/** GET /api/quizzes/{id}/results: aggregated results for every question. */
export function getQuizResults(
  id: number,
  signal?: AbortSignal,
): Promise<QuestionResult[]> {
  return getJson<QuestionResult[]>(`/api/quizzes/${id}/results`, signal);
}
