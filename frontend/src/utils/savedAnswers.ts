import type { AnswerResponse } from '../services/answerService.ts';
import type { QuizQuestion } from '../types.ts';

/** Answer responses for one quiz, keyed by question ID. */
export type SavedAnswers = Record<number, AnswerResponse>;

/**
 * Per-device persistence of a student's submitted answers, so a refresh or a
 * return visit shows the locked answers instead of silently allowing (and
 * double-counting) a resubmission. There is no student identity on the
 * backend, so the browser is the only place this can live.
 */
const storageKey = (quizId: number) => `quizzer:answers:${quizId}`;

function isAnswerResponse(value: unknown): value is AnswerResponse {
  if (!value || typeof value !== 'object') return false;
  const v = value as Record<string, unknown>;
  return (
    typeof v.answerOptionId === 'number' &&
    typeof v.questionId === 'number' &&
    typeof v.isCorrect === 'boolean' &&
    (v.correctAnswerOptionId === null || typeof v.correctAnswerOptionId === 'number')
  );
}

/** Reads saved answers; returns `{}` if storage is unavailable, empty or malformed. */
export function loadSavedAnswers(quizId: number): SavedAnswers {
  try {
    const raw = localStorage.getItem(storageKey(quizId));
    if (!raw) return {};
    const parsed: unknown = JSON.parse(raw);
    if (!parsed || typeof parsed !== 'object') return {};
    const answers: SavedAnswers = {};
    for (const value of Object.values(parsed)) {
      if (isAnswerResponse(value)) answers[value.questionId] = value;
    }
    return answers;
  } catch {
    return {};
  }
}

/** Saves answers (or clears them when empty). Storage failures are ignored. */
export function saveAnswers(quizId: number, answers: SavedAnswers): void {
  try {
    if (Object.keys(answers).length === 0) {
      localStorage.removeItem(storageKey(quizId));
    } else {
      localStorage.setItem(storageKey(quizId), JSON.stringify(answers));
    }
  } catch {
    // Private mode / blocked storage: answers simply won't survive a refresh.
  }
}

/**
 * Drops saved answers that no longer match the quiz (question or chosen option
 * deleted by a teacher since they were saved), so those questions can be answered again.
 */
export function matchSavedAnswers(answers: SavedAnswers, questions: QuizQuestion[]): SavedAnswers {
  const matched: SavedAnswers = {};
  for (const question of questions) {
    const answer = answers[question.id];
    if (answer && question.answerOptions.some((option) => option.id === answer.answerOptionId)) {
      matched[question.id] = answer;
    }
  }
  return matched;
}
