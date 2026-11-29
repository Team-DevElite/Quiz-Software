
import { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import {
  getQuizById,
  getQuizQuestions,
} from '../services/quizService.ts';
import { submitAnswer } from '../services/answerService.ts';
import {
  ErrorState,
  LoadingState,
} from '../components/PageStates.tsx';

export function QuizDetailPage() {
  const { id } = useParams<{ id: string }>();
  const quizId = Number(id);
  const validId = Number.isInteger(quizId) && quizId > 0;
  const [selectedAnswers, setSelectedAnswers] =
  useState<Record<number, number>>({});
  const [submissionResults, setSubmissionResults] =
  useState<Record<number, boolean>>({});
  const answerMutation = useMutation({
  mutationFn: (variables: {
    questionId: number;
    answerOptionId: number;
  }) => submitAnswer(variables.answerOptionId),

  onSuccess: (response) => {
    setSubmissionResults((current) => ({
      ...current,
      [response.questionId]: response.isCorrect,
    }));
  },
});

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

  if (!validId) {
    return (
      <ErrorState
        title="Invalid Quiz"
        message="The quiz ID in the URL is invalid."
      />
    );
  }

  if (quizQuery.isPending) {
    return (
      <LoadingState
        title="Loading Quiz..."
        message="Fetching quiz details."
      />
    );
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

  return (
    <section className="quiz-detail-page">
      <Link to="/" className="btn-secondary">
        &larr; Back to Quizzes
      </Link>

      <header className="page-header">
        <div>
          <h2 className="page-title">{quiz.name}</h2>
          <p>{quiz.description}</p>
          <p>
            <strong>Course:</strong> {quiz.courseCode}
          </p>
          <p>
            <strong>Created:</strong> {quiz.createdAt}
          </p>
        </div>
      </header>

      <section className="quiz-questions">
        <h3>Questions</h3>

        {questionsQuery.isPending && (
          <LoadingState
            title="Loading Questions..."
            message="Fetching quiz questions."
          />
        )}

        {questionsQuery.error && (
          <ErrorState
            title="Failed to Load Questions"
            message={questionsQuery.error.message}
            onRetry={() => void questionsQuery.refetch()}
          />
        )}

        {questionsQuery.data?.length === 0 && (
          <p>No questions are currently available for this quiz.</p>
        )}

        {questionsQuery.data?.map((question, index) => (
          <article className="quiz-question-card" key={question.id}>
            <h4>
              Question {index + 1}: {question.questionText}
            </h4>

            <p>
              <strong>Difficulty:</strong> {question.difficulty}
            </p>

            <ul>
  {question.answerOptions.map((option) => (
    <li key={option.id}>
      <label>
        <input
          type="radio"
          name={`question-${question.id}`}
          value={option.id}
          checked={selectedAnswers[question.id] === option.id}
          onChange={() =>
            setSelectedAnswers((current) => ({
              ...current,
              [question.id]: option.id,
            }))
          }
        />
        {' '}
        {option.optionText}
      </label>
    </li>
  ))}

</ul>

<button
  type="button"
  className="btn-primary"
  disabled={
    selectedAnswers[question.id] === undefined ||
    Object.prototype.hasOwnProperty.call(
      submissionResults,
      question.id
    ) ||
    answerMutation.isPending
  }
  onClick={() => {
    const answerOptionId = selectedAnswers[question.id];

    if (answerOptionId !== undefined) {
      answerMutation.mutate({
        questionId: question.id,
        answerOptionId,
      });
    }
  }}
>
  Submit Answer
</button>

{Object.prototype.hasOwnProperty.call(
  submissionResults,
  question.id
) && (
  <p role="status">
    {submissionResults[question.id]
      ? 'Correct answer!'
      : 'Incorrect answer.'}
  </p>
)}

{answerMutation.isError &&
  answerMutation.variables?.questionId === question.id && (
    <p role="alert">
      {answerMutation.error.message}
    </p>
  )}

</article>

        ))}
      </section>
    </section>
  );
}

export default QuizDetailPage;
