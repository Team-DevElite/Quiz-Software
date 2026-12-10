import { getJson, postJson, putJson, deleteJson } from './api.ts';

/** Body of `POST /api/quizzes/:id/reviews`. */
export interface CreateReviewRequest {
  nickname: string;
  /** 1 (worst) to 5 (best). */
  rating: number;
  comment: string;
}

/** Body of `PUT /api/quizzes/:quizId/reviews/:reviewId`. */
export type UpdateReviewRequest = CreateReviewRequest;

/** Saved review as returned by the backend. */
export interface ReviewResponse {
  id: number;
  quizId: number;
  nickname: string;
  rating: number;
  comment: string;
  createdAt: string;
}

export const MAX_NICKNAME_LENGTH = 50;
export const MAX_REVIEW_COMMENT_LENGTH = 1000;

/** Rating choices shown on the review form, worst to best. */
export const RATING_OPTIONS = [
  { value: 1, label: 'Useless' },
  { value: 2, label: 'Poor' },
  { value: 3, label: 'Ok' },
  { value: 4, label: 'Good' },
  { value: 5, label: 'Excellent' },
] as const;

/** Saves a student's review of a published quiz. */
export function submitReview(quizId: number, review: CreateReviewRequest): Promise<ReviewResponse> {
  return postJson<ReviewResponse, CreateReviewRequest>(`/api/quizzes/${quizId}/reviews`, review);
}

/** Loads only this published quiz's reviews, newest first. */
export function getQuizReviews(quizId: number, signal?: AbortSignal): Promise<ReviewResponse[]> {
  return getJson<ReviewResponse[]>(`/api/quizzes/${quizId}/reviews`, signal);
}

/** Updates an existing student review of a published quiz. */
export function updateReview(
  quizId: number,
  reviewId: number,
  review: UpdateReviewRequest,
): Promise<ReviewResponse> {
  return putJson<ReviewResponse, UpdateReviewRequest>(
    `/api/quizzes/${quizId}/reviews/${reviewId}`,
    review,
  );
}


/** Deletes an existing quiz review. */
export function deleteReview(
  quizId: number,
  reviewId: number,
): Promise<void> {
  return deleteJson(
    `/api/quizzes/${quizId}/reviews/${reviewId}`,
  );
}