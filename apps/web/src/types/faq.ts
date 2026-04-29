export interface FaqResponse {
  id: number;
  question: string;
  answer: string;
  questionTr: string | null;
  answerTr: string | null;
  category: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface FaqUpsertRequest {
  question: string;
  answer: string;
  questionTr?: string;
  answerTr?: string;
  category: string;
  isActive: boolean;
}

