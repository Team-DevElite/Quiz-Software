
import { Link, useLocation, useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { ErrorState, LoadingState } from '../components/PageStates.tsx';
import { getQuizById, getQuizResults } from '../services/quizService.ts';
import { readBackLink } from '../utils/backLink.ts';

export function QuizResultsPage() {
  const { id } = useParams<{ id: string }>();
  const backLink = readBackLink(useLocation().state);
  const quizId = Number(id);
  const validId = Number.isInteger(quizId) && quizId > 0;

  const quizQuery = useQuery({
    queryKey: ['quiz', quizId],
    queryFn: ({ signal }) => getQuizById(quizId, signal),
    enabled: validId,
  });

  const resultsQuery = useQuery({
    queryKey: ['quiz', quizId, 'results'],
    queryFn: ({ signal }) => getQuizResults(quizId, signal),
    enabled: validId,
  });

  if (!validId) {
    return (
      <ErrorState
        title="Invalid Quiz"
        message="The quiz ID in the URL is invalid."
      />
    );
  }

  if (quizQuery.isPending || resultsQuery.isPending) {
    return (
      <LoadingState
        title="Loading Quiz Results..."
        message="Calculating question statistics."
      />
    );
  }


  if (quizQuery.error || resultsQuery.error) {
    const errorMessage =
      quizQuery.error?.message ||
      resultsQuery.error?.message ||
      'Something went wrong while loading quiz results.';

    return (
      <ErrorState
        title="Failed to Load Quiz Results"
        message={errorMessage}
        onRetry={() => {
          void quizQuery.refetch();
          void resultsQuery.refetch();
        }}
      />
    );
  }


  const results = resultsQuery.data ?? [];

  const totalAnswers = results.reduce(
    (total, question) => total + question.totalAnswers,
    0
  );

  return (
    <section className="quiz-results-page">
      <Link to={backLink.backTo} className="btn-secondary">
        &larr; {backLink.backLabel}
      </Link>

      <header className="page-header results-page-header">
        <div>
          <h2 className="page-title">
            {quizQuery.data.name} — Results
          </h2>

          <p>Aggregated answers for each question in this quiz.</p>
        </div>
      </header>

      <section className="results-summary" aria-label="Quiz summary">
        <div className="result-summary-card">
          <span className="result-summary-label">Total questions</span>
          <strong>{results.length}</strong>
        </div>

        <div className="result-summary-card">
          <span className="result-summary-label">Total answers</span>
          <strong>{totalAnswers}</strong>
        </div>
      </section>

      {results.length === 0 ? (
        <p>This quiz does not have any questions yet.</p>
      ) : (
        <section className="question-results" aria-label="Question results">
          {results.map((question, index) => {
            const correctPercentage = question.totalAnswers === 0
              ? 0
              : Math.round(
                  (question.correctAnswers / question.totalAnswers) * 100
                );

            return (
              <article
                className="question-result-card"
                key={question.questionId}
              >
                <div className="question-result-heading">
                  <div>
                    <h3>
                      Question {index + 1}: {question.questionText}
                    </h3>

                    <span className="question-difficulty">
                      {question.questionDifficulty}
                    </span>
                  </div>

                  <strong className="correct-percentage">
                    {correctPercentage}% correct
                  </strong>
                </div>

                <div className="result-count-grid">
                  <div className="result-count">
                    <span>Total answers</span>
                    <strong>{question.totalAnswers}</strong>
                  </div>

                  <div className="result-count correct">
                    <span>Correct answers</span>
                    <strong>{question.correctAnswers}</strong>
                  </div>

                  <div className="result-count incorrect">
                    <span>Wrong answers</span>
                    <strong>{question.wrongAnswers}</strong>
                  </div>
                </div>

                <div
                  className="result-progress"
                  role="img"
                  aria-label={`${correctPercentage}% of submitted answers were correct`}
                >
                  <span style={{ width: `${correctPercentage}%` }} />
                </div>

                {question.totalAnswers === 0 && (
                  <p className="no-submissions">
                    No answers have been submitted for this question yet.
                  </p>
                )}
              </article>
            );
          })}
        </section>
      )}
    </section>
  );
}

export default QuizResultsPage;
