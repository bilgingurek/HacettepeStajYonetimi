export interface FaqResponse {
  id: number;
  question: string;
  answer: string;
  questionTr: string | null;
  answerTr: string | null;

  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface FaqUpsertRequest {
  question: string;
  answer: string;
  questionTr?: string;
  answerTr?: string;

  isActive: boolean;
}

