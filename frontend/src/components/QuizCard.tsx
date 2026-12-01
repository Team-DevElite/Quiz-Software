
import type { Quiz } from '../types.ts';
import { Link } from 'react-router-dom';

interface QuizCardProps {
  quiz: Quiz;
  onTakeQuiz?: (quiz: Quiz) => void;
}

export function QuizCard({ quiz, onTakeQuiz }: QuizCardProps) {
  const course = quiz.courseCode || quiz.course_code || 'General';

  const handleTakeQuiz = () => {
    if (onTakeQuiz) {
      onTakeQuiz(quiz);
    } else {
      alert(`Starting quiz: "${quiz.name}" (Quiz player feature is under development).`);
    }
  };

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

      <h3 className="quiz-title">{quiz.name}</h3>
      <p className="quiz-description">{quiz.description}</p>

      <div className="quiz-card-footer">
        {quiz.createdAt && (
          <span className="quiz-date">
            Added on {quiz.createdAt}
          </span>
        )}

        <div className="quiz-card-actions">
          <Link to={`/quizzes/${quiz.id}/results`} className="btn-results">
            Results
          </Link>

          <button
            type="button"
            className="btn-take-quiz"
            onClick={handleTakeQuiz}
            aria-label={`Take quiz ${quiz.name}`}
          >
            Take Quiz &rarr;
          </button>
        </div>
      </div>
    </article>
  );
}

export default QuizCard;
