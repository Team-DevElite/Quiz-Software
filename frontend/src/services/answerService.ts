
import { postJson } from './api.ts';

export interface AnswerResponse {
  id: number;
  answerOptionId: number;
  questionId: number;
  isCorrect: boolean;
  /** The question's correct option, revealed after submission; null if none is marked correct. */
  correctAnswerOptionId: number | null;
}

export function submitAnswer(
  answerOptionId: number,
): Promise<AnswerResponse> {
  return postJson<AnswerResponse, { answerOptionId: number }>(
    '/api/answers',
    { answerOptionId },
  );
}
