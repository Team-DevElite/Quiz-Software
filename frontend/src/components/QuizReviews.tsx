
import { useEffect, useRef, useState, type FormEvent } from 'react';
import { useLocation } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  deleteReview,
  getQuizReviews,
  MAX_NICKNAME_LENGTH,
  MAX_REVIEW_COMMENT_LENGTH,
  RATING_OPTIONS,
  updateReview,
  type ReviewResponse,
} from '../services/reviewService.ts';
import { formatDate } from '../utils/format.ts';
import { ErrorState, LoadingState } from './PageStates.tsx';

/** Student opinions displayed independently of quiz questions and answer progress. */
export function QuizReviews({ quizId, pageReady }: { quizId: number; pageReady: boolean }) {
  const sectionRef = useRef<HTMLElement>(null);
  const { hash } = useLocation();
  const [editingId, setEditingId] = useState<number | null>(null);

  const queryClient = useQueryClient();

  // Delete review mutation
  const deleteMutation = useMutation({
    mutationFn: (reviewId: number) => deleteReview(quizId, reviewId),
    onSuccess: () => {
      void queryClient.invalidateQueries({
        queryKey: ['quiz', quizId, 'reviews'],
      });
    },
  });

  const reviewsQuery = useQuery({
    queryKey: ['quiz', quizId, 'reviews'],
    queryFn: ({ signal }) => getQuizReviews(quizId, signal),
  });

  // Derive the summary from the same cache as the cards so mutations refresh both.
  const reviews = reviewsQuery.data ?? [];
  const reviewCount = reviews.length;
  const averageRating = reviewCount === 0
    ? 0
    : reviews.reduce((total, review) => total + review.rating, 0) / reviewCount;

  // Wait for the final page height so the browser does not clamp the anchor scroll
  // while question/review placeholders are still being replaced.
  useEffect(() => {
    if (hash !== '#quiz-reviews' || !pageReady || reviewsQuery.isPending) return;
    const frame = requestAnimationFrame(() => {
      sectionRef.current?.scrollIntoView({ block: 'start', behavior: 'instant' });
    });
    return () => cancelAnimationFrame(frame);
  }, [hash, quizId, pageReady, reviewsQuery.isPending]);

  return (
    <section ref={sectionRef} id="quiz-reviews" className="quiz-reviews" aria-labelledby="quiz-reviews-title">
      <h3 id="quiz-reviews-title">Student reviews</h3>

      {reviewsQuery.isPending && (
        <LoadingState title="Loading Reviews..." message="Fetching student opinions." />
      )}

      {reviewsQuery.isError && (
        <ErrorState
          title="Failed to Load Reviews"
          message={reviewsQuery.error.message}
          onRetry={() => void reviewsQuery.refetch()}
        />
      )}

      {reviewsQuery.isSuccess && (
        <p aria-live="polite">
          {reviewCount} {reviewCount === 1 ? 'review' : 'reviews'} · Average rating: {averageRating.toFixed(1)} / 5
          {reviewCount > 0 && ' · Newest first'}
        </p>
      )}

      {reviewsQuery.isSuccess && (
        reviewCount === 0 ? (
          <p>No reviews yet. Be the first to share your thoughts!</p>
        ) : (
          <>
            <ul className="review-list">
              {reviews.map((review) => (
                <li key={review.id} className="review-card">
                  <article>
                    {editingId === review.id ? (
                      <ReviewEditForm
                        key={review.id}
                        quizId={quizId}
                        review={review}
                        onCancel={() => setEditingId(null)}
                        onSaved={() => setEditingId(null)}
                      />
                    ) : (
                      <>
                        <div className="review-card-header">
                          <h4>{review.nickname}</h4>

                          <div className="review-card-actions">
                            <button
                              type="button"
                              className="btn-secondary btn-edit-review"
                              onClick={() => setEditingId(review.id)}
                              aria-label={`Edit review by ${review.nickname}`}
                            >
                              Edit
                            </button>

                            <button
                              type="button"
                              className="btn-secondary"
                              disabled={deleteMutation.isPending}
                              onClick={() => {
                                if (window.confirm('Are you sure you want to delete this review?')) {
                                  deleteMutation.mutate(review.id);
                                }
                              }}
                              aria-label={`Delete review by ${review.nickname}`}
                            >
                              {deleteMutation.isPending && deleteMutation.variables === review.id
                                ? 'Deleting...'
                                : 'Delete'}
                            </button>
                          </div>
                        </div>

                        <p>
                          Rating: <strong>{review.rating} / 5</strong> ·{' '}
                          <time dateTime={review.createdAt}>
                            {formatDate(review.createdAt.slice(0, 10))}
                          </time>
                        </p>

                        <p className="review-comment">{review.comment}</p>
                      </>
                    )}
                  </article>
                </li>
              ))}
            </ul>

            {deleteMutation.isError && (
              <p role="alert" className="answer-error">
                Failed to delete review: {deleteMutation.error.message}
              </p>
            )}
          </>
        )
      )}
    </section>
  );
}

/** Inline form mounted when editing a review card; initializes from props without effects. */
function ReviewEditForm({
  quizId,
  review,
  onCancel,
  onSaved,
}: {
  quizId: number;
  review: ReviewResponse;
  onCancel: () => void;
  onSaved: () => void;
}) {
  const queryClient = useQueryClient();
  const [nickname, setNickname] = useState(review.nickname);
  const [rating, setRating] = useState(review.rating);
  const [comment, setComment] = useState(review.comment);

  const updateMutation = useMutation({
    mutationFn: () =>
      updateReview(quizId, review.id, {
        nickname: nickname.trim(),
        rating,
        comment: comment.trim(),
      }),
    onSuccess: (updated) => {
      // Update cached reviews immediately so the card reflects changes without flicker,
      // then revalidate in the background to stay in sync with the server.
      queryClient.setQueryData<ReviewResponse[]>(
        ['quiz', quizId, 'reviews'],
        (current) => current?.map((item) => (item.id === updated.id ? updated : item)),
      );

      void queryClient.invalidateQueries({
        queryKey: ['quiz', quizId, 'reviews'],
      });

      onSaved();
    },
  });

  const trimmedNickname = nickname.trim();
  const trimmedComment = comment.trim();

  const canSave =
    trimmedNickname.length > 0 &&
    trimmedNickname.length <= MAX_NICKNAME_LENGTH &&
    rating >= 1 &&
    rating <= 5 &&
    trimmedComment.length > 0 &&
    trimmedComment.length <= MAX_REVIEW_COMMENT_LENGTH &&
    !updateMutation.isPending;

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (canSave) updateMutation.mutate();
  };

  const nicknameId = `edit-review-nickname-${review.id}`;
  const ratingName = `edit-review-rating-${review.id}`;
  const commentId = `edit-review-comment-${review.id}`;

  return (
    <form className="review-edit-form" onSubmit={handleSubmit}>
      <h4 className="review-edit-title">Edit review</h4>

      <label htmlFor={nicknameId} className="review-label">
        Nickname *
      </label>

      <input
        id={nicknameId}
        className="review-input"
        type="text"
        required
        maxLength={MAX_NICKNAME_LENGTH}
        value={nickname}
        disabled={updateMutation.isPending}
        onChange={(event) => setNickname(event.target.value)}
      />

      <fieldset className="review-rating" disabled={updateMutation.isPending}>
        <legend>Rating *</legend>

        {RATING_OPTIONS.map(({ value, label }) => (
          <label key={value}>
            <input
              type="radio"
              name={ratingName}
              value={value}
              checked={rating === value}
              onChange={() => setRating(value)}
            />
            {value} - {label}
          </label>
        ))}
      </fieldset>

      <label htmlFor={commentId} className="review-label">
        Review *
      </label>

      <textarea
        id={commentId}
        className="review-input"
        rows={4}
        required
        maxLength={MAX_REVIEW_COMMENT_LENGTH}
        value={comment}
        disabled={updateMutation.isPending}
        onChange={(event) => setComment(event.target.value)}
      />

      <p className="review-form-hint">
        {comment.length} / {MAX_REVIEW_COMMENT_LENGTH}
      </p>

      <div className="review-edit-actions">
        <button type="submit" className="btn-primary" disabled={!canSave}>
          {updateMutation.isPending ? 'Saving…' : 'Save changes'}
        </button>

        <button
          type="button"
          className="btn-secondary"
          disabled={updateMutation.isPending}
          onClick={onCancel}
        >
          Cancel
        </button>
      </div>

      {updateMutation.isError && (
        <p role="alert" className="answer-error">
          {updateMutation.error.message}
        </p>
      )}
    </form>
  );
}
