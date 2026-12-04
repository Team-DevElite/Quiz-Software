import { useEffect, useRef } from 'react';
import { useLocation } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { getQuizReviews } from '../services/reviewService.ts';
import { formatDate } from '../utils/format.ts';
import { ErrorState, LoadingState } from './PageStates.tsx';

/** Student opinions displayed independently of quiz questions and answer progress. */
export function QuizReviews({ quizId, pageReady }: { quizId: number; pageReady: boolean }) {
  const sectionRef = useRef<HTMLElement>(null);
  const { hash } = useLocation();

  const reviewsQuery = useQuery({
    queryKey: ['quiz', quizId, 'reviews'],
    queryFn: ({ signal }) => getQuizReviews(quizId, signal),
  });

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
        reviewsQuery.data.length === 0 ? (
          <p>No reviews yet. Be the first to share your thoughts!</p>
        ) : (
          <>
            <p>{reviewsQuery.data.length} {reviewsQuery.data.length === 1 ? 'review' : 'reviews'} · Newest first</p>
            <ul className="review-list">
              {reviewsQuery.data.map((review) => (
                <li key={review.id} className="review-card">
                  <article>
                    <h4>{review.nickname}</h4>
                    <p>Rating: <strong>{review.rating} / 5</strong> · <time dateTime={review.createdAt}>{formatDate(review.createdAt.slice(0, 10))}</time></p>
                    <p className="review-comment">{review.comment}</p>
                  </article>
                </li>
              ))}
            </ul>
          </>
        )
      )}
    </section>
  );
}
