
/** Category as returned inside quiz JSON. */
export interface Category {
  id: number;
  name: string;
  description?: string | null;
}

export interface Quiz {
  id: number;
  name: string;
  description: string;
  courseCode: string;
  course_code?: string;
  isPublished: boolean;
  createdAt?: string;
  /** null when the teacher has not assigned a category. */
  category?: Category | null;
}

export interface QuizDetail {
  id: number;
  name: string;
  description: string;
  courseCode: string;
  createdAt: string;
}

export interface AnswerOption {
  id: number;
  optionText: string;
}

export interface QuizQuestion {
  id: number;
  questionText: string;
  difficulty: string;
  answerOptions: AnswerOption[];
}
