import type { Quiz } from '../types.ts';
import { Link } from 'react-router-dom';
import type { BackLinkState } from '../utils/backLink.ts';
import { formatDate } from '../utils/format.ts';

interface QuizCardProps {
  quiz: Quiz;
  /** Router state so the quiz/results pages can link back to the list this card is in. */
  backLink?: BackLinkState;
}

export function QuizCard({ quiz, backLink }: QuizCardProps) {
  const course = quiz.courseCode || quiz.course_code || 'General';
  const quizPath = `/quizzes/${quiz.id}`;

  return (
    <article className="quiz-card" data-testid={`quiz-card-${quiz.id}`}>
      <div className="quiz-card-header">
        <div className="quiz-card-badges">
          <span className="course-badge">{course}</span>

          {quiz.category ? (
            <span
              className="category-badge"
              title={quiz.category.description || quiz.category.name}
            >
              {quiz.category.name}
            </span>
          ) : (
            <span className="category-badge uncategorized">Uncategorized</span>
          )}
        </div>

        <span className="status-badge published">Published</span>
      </div>

      <h3 className="quiz-title">
        <Link to={quizPath} state={backLink} className="quiz-title-link">
          {quiz.name}
        </Link>
      </h3>
      <p className="quiz-description">{quiz.description}</p>

      <div className="quiz-card-footer">
        {quiz.createdAt && (
          <span className="quiz-date">
            Added {formatDate(quiz.createdAt)}
          </span>
        )}

        <div className="quiz-card-actions">
          <Link
            to={`${quizPath}#quiz-reviews`}
            state={backLink}
            className="btn-results"
            aria-label={`See reviews for ${quiz.name}`}
          >
            See Reviews
          </Link>

          <Link to={`${quizPath}/results`} state={backLink} className="btn-results">
            Results
          </Link>

          <Link
            to={quizPath}
            state={backLink}
            className="btn-take-quiz"
            aria-label={`Take quiz ${quiz.name}`}
          >
            Take Quiz &rarr;
          </Link>
        </div>
      </div>
    </article>
  );
}

export default QuizCard;
