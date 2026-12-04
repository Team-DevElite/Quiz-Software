import { useEffect, useRef, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { getQuizById, getQuizQuestions } from '../services/quizService.ts';
import type { AnswerResponse } from '../services/answerService.ts';
import type { QuizQuestion } from '../types.ts';
import { ErrorState, LoadingState } from '../components/PageStates.tsx';
import { QuizReviews } from '../components/QuizReviews.tsx';
import { QuestionCard } from '../components/QuestionCard.tsx';
import { readBackLink, type BackLinkState } from '../utils/backLink.ts';
import { formatDate } from '../utils/format.ts';
import {
  loadSavedAnswers,
  matchSavedAnswers,
  saveAnswers,
  type SavedAnswers,
} from '../utils/savedAnswers.ts';

/** Route `/quizzes/:id`: take a published quiz one submitted answer at a time. */
export function QuizDetailPage() {
  const { id } = useParams<{ id: string }>();
  const location = useLocation();
  const backLink = readBackLink(location.state);
  const queryClient = useQueryClient();

  const quizId = Number(id);
  const validId = Number.isInteger(quizId) && quizId > 0;

  /**
   * Answer responses keyed by question ID; drives progress, locking and the summary.
   * Restored from this device so a refresh doesn't reopen (and double-count) answered questions.
   * Tagged with the quiz ID so navigating between quizzes never shows another quiz's answers.
   */
  const [saved, setSaved] = useState(() => ({ quizId, answers: loadSavedAnswers(quizId) }));
  const savedAnswers = saved.quizId === quizId ? saved.answers : loadSavedAnswers(quizId);
  /** Bumped on retake to remount the question cards and clear their local selections. */
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    if (validId) saveAnswers(saved.quizId, saved.answers);
  }, [saved, validId]);

  const quizQuery = useQuery({
    queryKey: ['quiz', quizId],
    queryFn: ({ signal }) => getQuizById(quizId, signal),
    enabled: validId,
  });

  const questionsQuery = useQuery({
    queryKey: ['quiz', quizId, 'questions'],
    queryFn: ({ signal }) => getQuizQuestions(quizId, signal),
    enabled: validId,
  });

  const handleAnswered = (response: AnswerResponse) => {
    setSaved((current) => ({
      quizId,
      answers: {
        ...(current.quizId === quizId ? current.answers : loadSavedAnswers(quizId)),
        [response.questionId]: response,
      },
    }));
    // Aggregated results changed; refetch them next time the results page is shown.
    void queryClient.invalidateQueries({ queryKey: ['quiz', quizId, 'results'] });
  };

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

  const handleRetake = () => {
    setSaved({ quizId, answers: {} });
    setAttempt((current) => current + 1);
    window.scrollTo({ top: 0 });
  };

  const quiz = quizQuery.data;
  const questions = questionsQuery.data;
  // Ignore saved answers for questions/options a teacher has since removed.
  const results: SavedAnswers = questions ? matchSavedAnswers(savedAnswers, questions) : {};

  return (
    <section className="quiz-player">
      <Link to={backLink.backTo} className="back-link">
        ← {backLink.backLabel}
      </Link>

      <header className="quiz-hero">
        <div className="quiz-card-badges">
          <span className="course-badge">{quiz.courseCode || 'General'}</span>
          {quiz.category ? (
            <span className="category-badge" title={quiz.category.description || quiz.category.name}>
              {quiz.category.name}
            </span>
          ) : (
            <span className="category-badge uncategorized">Uncategorized</span>
          )}
        </div>

        <h2 className="quiz-hero-title">{quiz.name}</h2>
        {quiz.description && <p className="quiz-hero-description">{quiz.description}</p>}

        <p className="quiz-hero-meta">
          {questions && (
            <span>
              {questions.length} {questions.length === 1 ? 'question' : 'questions'}
            </span>
          )}
          {quiz.createdAt && <span>Added {formatDate(quiz.createdAt)}</span>}
        </p>

        <Link
            to={`/quizzes/${quiz.id}/review`}
            state={{ backTo: location.pathname, backLabel: quiz.name }}
            className="btn-secondary"
          >
            Review this quiz
        </Link>
      </header>

      <QuizReviews quizId={quiz.id} pageReady={!questionsQuery.isPending} />

      {questionsQuery.isPending && (
        <LoadingState title="Loading Questions..." message="Fetching quiz questions." />
      )}

      {questionsQuery.error && (
        <ErrorState
          title="Failed to Load Questions"
          message={questionsQuery.error.message}
          onRetry={() => void questionsQuery.refetch()}
        />
      )}

      {questions?.length === 0 && (
        <div className="no-results-state">
          <h3>No questions yet</h3>
          <p>This quiz doesn&apos;t have any questions. Check back once your teacher adds some.</p>
        </div>
      )}

      {questions && questions.length > 0 && (
        <>
          <QuizProgress questions={questions} results={results} onRetake={handleRetake} />

          <ol className="question-list" key={attempt}>
            {questions.map((question, index) => (
              <QuestionCard
                key={question.id}
                question={question}
                index={index}
                total={questions.length}
                result={results[question.id]}
                onAnswered={handleAnswered}
              />
            ))}
          </ol>

          <QuizSummary
            quizId={quiz.id}
            questions={questions}
            results={results}
            backLink={backLink}
            onRetake={handleRetake}
          />
        </>
      )}
    </section>
  );
}

/** Sticky "3 of 6 answered" bar; each segment jumps to its question and shows its outcome. */
function QuizProgress({
  questions,
  results,
  onRetake,
}: {
  questions: QuizQuestion[];
  results: SavedAnswers;
  onRetake: () => void;
}) {
  const answered = questions.filter((q) => results[q.id]).length;
  const correct = questions.filter((q) => results[q.id]?.isCorrect).length;

  return (
    <nav className="quiz-progress" aria-label="Quiz progress">
      <p className="quiz-progress-text">
        <strong>{answered}</strong> of {questions.length} answered
        {answered > 0 && <span className="quiz-progress-correct"> · {correct} correct</span>}
      </p>
      <ol className="quiz-progress-segments">
        {questions.map((question, index) => {
          const result = results[question.id];
          const status = !result ? 'pending' : result.isCorrect ? 'correct' : 'incorrect';
          const label = !result ? 'not answered' : result.isCorrect ? 'correct' : 'incorrect';
          return (
            <li key={question.id}>
              <a
                href={`#question-${question.id}`}
                className={`quiz-progress-segment is-${status}`}
                aria-label={`Question ${index + 1}: ${label}`}
                title={`Question ${index + 1}: ${label}`}
              />
            </li>
          );
        })}
      </ol>
      {answered > 0 && (
        <button type="button" className="btn-text" onClick={onRetake}>
          ↺ Start over
        </button>
      )}
    </nav>
  );
}

/** Score card shown once every question is answered. */
function QuizSummary({
  quizId,
  questions,
  results,
  backLink,
  onRetake,
}: {
  quizId: number;
  questions: QuizQuestion[];
  results: SavedAnswers;
  backLink: BackLinkState;
  onRetake: () => void;
}) {
  const headingRef = useRef<HTMLHeadingElement>(null);
  const complete = questions.every((q) => results[q.id]);
  // Already complete on arrival (restored answers) should not yank the page down.
  const wasComplete = useRef(complete);

  // Bring the score into view (and focus) the moment the last answer comes in.
  useEffect(() => {
    const justCompleted = complete && !wasComplete.current;
    wasComplete.current = complete;
    if (!justCompleted || !headingRef.current) return;
    const reduceMotion = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
    headingRef.current.scrollIntoView({ behavior: reduceMotion ? 'auto' : 'smooth', block: 'center' });
    headingRef.current.focus({ preventScroll: true });
  }, [complete]);

  if (!complete) return null;

  const correct = questions.filter((q) => results[q.id].isCorrect).length;
  const percentage = Math.round((correct / questions.length) * 100);
  const message =
    percentage === 100
      ? 'Perfect score!'
      : percentage >= 70
        ? 'Great job!'
        : percentage >= 40
          ? 'Good effort. Review the highlighted answers above.'
          : 'Keep practicing. Review the correct answers above.';

  return (
    <section className="quiz-summary" aria-labelledby="quiz-summary-title">
      <div
        className="quiz-summary-score"
        style={{ ['--score' as string]: `${percentage}%` }}
        aria-hidden="true"
      >
        <span>{percentage}%</span>
      </div>
      <div className="quiz-summary-body">
        <h3 id="quiz-summary-title" ref={headingRef} tabIndex={-1}>
          Quiz complete
        </h3>
        <p>
          You answered <strong>{correct} of {questions.length}</strong> questions correctly. {message}
        </p>
        <div className="quiz-summary-actions">
          <Link to={`/quizzes/${quizId}/results`} state={backLink} className="btn-primary">
            See class results
          </Link>
          <button type="button" className="btn-secondary" onClick={onRetake}>
            ↺ Retake quiz
          </button>
          <Link to={backLink.backTo} className="btn-secondary">
            ← {backLink.backLabel}
          </Link>
        </div>
      </div>
    </section>
  );
}

export default QuizDetailPage;
