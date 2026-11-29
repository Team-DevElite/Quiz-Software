
import { postJson } from './api.ts';

export interface AnswerResponse {
  id: number;
  answerOptionId: number;
  questionId: number;
  isCorrect: boolean;
}

export function submitAnswer(
  answerOptionId: number,
): Promise<AnswerResponse> {
  return postJson<AnswerResponse, { answerOptionId: number }>(
    '/api/answers',
    { answerOptionId },
  );
}
