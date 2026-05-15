export type QuestionType = 'RATING' | 'MULTIPLE_CHOICE' | 'TEXT';

export interface SurveyOption {
  id: number;
  optionText: string;
  orderIndex: number;
}

export interface SurveyQuestion {
  id: number;
  questionText: string;
  questionType: QuestionType;
  orderIndex: number;
  archived: boolean;
  options: SurveyOption[];
}

export interface SurveyDetail {
  id: number;
  academicPeriodId: number;
  title: string;
  description: string | null;
  active: boolean;
  responseEditDeadline: string | null;
  questions: SurveyQuestion[];
  createdAt: string;
  updatedAt: string;
}

export interface SurveySummary {
  id: number;
  academicPeriodId: number;
  title: string;
  active: boolean;
  responseEditDeadline: string | null;
  submissionCount: number;
  createdAt: string;
}

export interface SurveyStatus {
  surveyExists: boolean;
  alreadySubmitted: boolean;
  editable: boolean;
  surveyId: number | null;
  surveyTitle: string | null;
  responseEditDeadline: string | null;
  submittedAt: string | null;
  submissionUpdatedAt: string | null;
}

export interface AnswerItem {
  questionId: number;
  ratingValue?: number;
  optionId?: number;
  textValue?: string;
}

export interface SubmitSurveyRequest {
  answers: AnswerItem[];
}

export interface SurveyAnswerResponse {
  questionId: number;
  ratingValue?: number;
  optionId?: number;
  textValue?: string;
}

export interface StudentSurveyDetail extends SurveyDetail {
  alreadySubmitted: boolean;
  editable: boolean;
  submittedAt: string | null;
  submissionUpdatedAt: string | null;
  answers: SurveyAnswerResponse[];
}

export interface QuestionStatistics {
  questionId: number;
  questionText: string;
  questionType: QuestionType;
  archived: boolean;
  answerCount: number;
  averageRating?: number;
  ratingDistribution?: Record<string, number>;
  optionDistribution?: Record<string, number>;
  textAnswers?: string[];
}

export interface SurveyStatistics {
  surveyId: number;
  surveyTitle: string;
  academicPeriodId: number;
  totalSubmissions: number;
  questions: QuestionStatistics[];
}

export interface CreateSurveyRequest {
  academicPeriodId: number;
  title: string;
  description?: string;
  responseEditDeadline?: string | null;
}

export interface UpdateSurveyRequest {
  title: string;
  description?: string;
  active?: boolean;
  responseEditDeadline?: string | null;
}

export interface CreateQuestionRequest {
  questionText: string;
  questionType: QuestionType;
  options?: string[];
}
