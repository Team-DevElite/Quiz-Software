import { useState, type FormEvent } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { getQuizById } from '../services/quizService.ts';
import {
  MAX_NICKNAME_LENGTH,
  MAX_REVIEW_COMMENT_LENGTH,
  RATING_OPTIONS,
  submitReview,
} from '../services/reviewService.ts';
import { ErrorState, LoadingState } from '../components/PageStates.tsx';
import { readBackLink } from '../utils/backLink.ts';

/** Route `/quizzes/:id/review`: nickname, 1-5 rating and a written review. */
export function ReviewPage() {
  const { id } = useParams<{ id: string }>();
  const location = useLocation();
  const queryClient = useQueryClient();
  const backLink = readBackLink(location.state);

  const quizId = Number(id);
  const validId = Number.isInteger(quizId) && quizId > 0;

  const [nickname, setNickname] = useState('');
  const [rating, setRating] = useState(0);
  const [comment, setComment] = useState('');

  const quizQuery = useQuery({
    queryKey: ['quiz', quizId],
    queryFn: ({ signal }) => getQuizById(quizId, signal),
    enabled: validId,
  });

  const reviewMutation = useMutation({
    mutationFn: () => submitReview(quizId, { nickname: nickname.trim(), rating, comment: comment.trim() }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['quiz', quizId, 'reviews'] }),
  });

  if (!validId) {
    return <ErrorState title="Invalid Quiz" message="The quiz ID in the URL is invalid." />;
  }
  if (quizQuery.isPending) {
    return <LoadingState title="Loading Quiz..." message="Fetching quiz details." />;
  }
  if (quizQuery.error) {
    return (
      <ErrorState
        title="Failed to Load Quiz"
        message={quizQuery.error.message}
        onRetry={() => void quizQuery.refetch()}
      />
    );
  }

  const quiz = quizQuery.data;
  const quizPath = `/quizzes/${quiz.id}`;
  const canSubmit =
    nickname.trim().length > 0 && rating > 0 && comment.trim().length > 0 && !reviewMutation.isPending;

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (canSubmit) reviewMutation.mutate();
  };

  if (reviewMutation.isSuccess) {
    return (
      <section className="review-form">
        <h2>Thanks for your review, {reviewMutation.data.nickname}!</h2>
        <p role="status" className="answer-feedback is-correct">
          ✓ You rated &ldquo;{quiz.name}&rdquo; {reviewMutation.data.rating} / 5.
        </p>
        <div className="quiz-summary-actions">
          <Link to={quizPath} state={backLink} className="btn-primary">
            Back to the quiz
          </Link>
          <Link to={backLink.backTo} className="btn-secondary">
            ← {backLink.backLabel}
          </Link>
        </div>
      </section>
    );
  }

  return (
    <section className="review-form">
      <Link to={quizPath} className="back-link">
        ← Back to quiz
      </Link>
      <h2>Add a review for &ldquo;{quiz.name}&rdquo;</h2>

      <form onSubmit={handleSubmit}>
        <label htmlFor="review-nickname" className="review-label">
          Nickname *
        </label>
        <input
          id="review-nickname"
          className="review-input"
          type="text"
          required
          maxLength={MAX_NICKNAME_LENGTH}
          value={nickname}
          disabled={reviewMutation.isPending}
          onChange={(event) => setNickname(event.target.value)}
        />

        <fieldset className="review-rating" disabled={reviewMutation.isPending}>
          <legend>Rating *</legend>
          {RATING_OPTIONS.map(({ value, label }) => (
            <label key={value}>
              <input
                type="radio"
                name="review-rating"
                value={value}
                checked={rating === value}
                onChange={() => setRating(value)}
              />
              {value} - {label}
            </label>
          ))}
        </fieldset>

        <label htmlFor="review-comment" className="review-label">
          Review *
        </label>
        <textarea
          id="review-comment"
          className="review-input"
          rows={4}
          required
          maxLength={MAX_REVIEW_COMMENT_LENGTH}
          value={comment}
          disabled={reviewMutation.isPending}
          onChange={(event) => setComment(event.target.value)}
        />
        <p className="review-form-hint">
          {comment.length} / {MAX_REVIEW_COMMENT_LENGTH}
        </p>

        <div className="question-footer">
          <button type="submit" className="btn-primary" disabled={!canSubmit}>
            {reviewMutation.isPending ? 'Submitting…' : 'Submit your review'}
          </button>
        </div>

        {reviewMutation.isError && (
          <p role="alert" className="answer-error">
            {reviewMutation.error.message}
          </p>
        )}
      </form>
    </section>
  );
}

export default ReviewPage;