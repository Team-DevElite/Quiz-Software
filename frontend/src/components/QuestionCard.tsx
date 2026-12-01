import { useId, useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import type { QuizQuestion } from '../types.ts';
import { submitAnswer, type AnswerResponse } from '../services/answerService.ts';

interface QuestionCardProps {
  question: QuizQuestion;
  /** Zero-based position in the quiz. */
  index: number;
  total: number;
  /** Server response once this question has been answered; locks the card. */
  result?: AnswerResponse;
  onAnswered: (response: AnswerResponse) => void;
}

/**
 * One quiz question: selectable answer rows, a submit button, and inline feedback.
 * Each card owns its own mutation so submitting one question never blocks or
 * clears errors on another.
 */
export function QuestionCard({ question, index, total, result, onAnswered }: QuestionCardProps) {
  const headingId = useId();
  const [selectedOptionId, setSelectedOptionId] = useState<number>();

  const answerMutation = useMutation({
    mutationFn: (answerOptionId: number) => submitAnswer(answerOptionId),
    onSuccess: onAnswered,
  });

  const answered = result !== undefined;
  const locked = answered || answerMutation.isPending;
  const status = !answered ? 'pending' : result.isCorrect ? 'correct' : 'incorrect';

  return (
    <li id={`question-${question.id}`} className={`question-card is-${status}`}>
      <div className="question-card-header">
        <span className="question-number">
          Question {index + 1} of {total}
        </span>
        <DifficultyBadge difficulty={question.difficulty} />
      </div>

      <h3 id={headingId} className="question-text">
        {question.questionText}
      </h3>

      <div className="answer-options" role="radiogroup" aria-labelledby={headingId}>
        {question.answerOptions.map((option) => {
          const { className, tag } = optionState(option.id, selectedOptionId, result);
          return (
            <label key={option.id} className={`answer-option ${className}`}>
              <input
                type="radio"
                name={`question-${question.id}`}
                value={option.id}
                checked={(result?.answerOptionId ?? selectedOptionId) === option.id}
                disabled={locked}
                onChange={() => setSelectedOptionId(option.id)}
              />
              <span className="answer-option-text">{option.optionText}</span>
              {tag && <span className="answer-option-tag">{tag}</span>}
            </label>
          );
        })}
      </div>

      <div className="question-footer">
        {!answered && (
          <>
            <button
              type="button"
              className="btn-primary"
              disabled={selectedOptionId === undefined || answerMutation.isPending}
              onClick={() => {
                if (selectedOptionId !== undefined) answerMutation.mutate(selectedOptionId);
              }}
            >
              {answerMutation.isPending ? 'Checking…' : 'Submit answer'}
            </button>
            {selectedOptionId === undefined && (
              <span className="question-hint">Select an answer to submit.</span>
            )}
          </>
        )}

        {/* Always rendered so screen readers announce the feedback when it appears. */}
        <div role="status" className="answer-feedback-region">
          {answered && (
            <p className={`answer-feedback is-${status}`}>
              {result.isCorrect
                ? '✓ Correct!'
                : result.correctAnswerOptionId !== null
                  ? '✗ Not quite. The correct answer is highlighted above.'
                  : '✗ Incorrect.'}
            </p>
          )}
        </div>

        {answerMutation.isError && (
          <p role="alert" className="answer-error">
            {answerMutation.error.message}
          </p>
        )}
      </div>
    </li>
  );
}

/** Visual state and trailing label for one answer row. */
function optionState(
  optionId: number,
  selectedOptionId: number | undefined,
  result: AnswerResponse | undefined,
): { className: string; tag?: string } {
  if (!result) {
    return { className: optionId === selectedOptionId ? 'is-selected' : '' };
  }
  const chosen = optionId === result.answerOptionId;
  if (chosen && result.isCorrect) return { className: 'is-correct', tag: '✓ Your answer' };
  if (chosen) return { className: 'is-incorrect', tag: '✗ Your answer' };
  if (optionId === result.correctAnswerOptionId) {
    return { className: 'is-revealed', tag: '✓ Correct answer' };
  }
  return { className: 'is-muted' };
}

/** Colored pill for Easy / Normal / Hard (unknown values get a neutral style). */
export function DifficultyBadge({ difficulty }: { difficulty: string }) {
  const level = difficulty.trim().toLowerCase();
  const known = ['easy', 'normal', 'hard'].includes(level);
  return (
    <span className={`difficulty-badge ${known ? `difficulty-${level}` : ''}`}>{difficulty}</span>
  );
}

export default QuestionCard;
