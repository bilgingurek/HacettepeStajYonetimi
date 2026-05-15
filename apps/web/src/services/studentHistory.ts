import { API_BASE_URL } from './api';

const TOKEN_KEY = 'iwms_token';

function getAuthHeader(): HeadersInit {
  const token = localStorage.getItem(TOKEN_KEY);
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function handleResponse<T>(res: Response): Promise<T> {
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export type InternshipStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'RULE_CHECK_FAILED'
  | 'WAITING_COMPANY_CONFIRMATION'
  | 'WAITING_DOCUMENTS'
  | 'UNDER_REVIEW'
  | 'REVISION_REQUIRED'
  | 'APPROVED'
  | 'REJECTED'
  | 'INVALIDATED'
  | 'COMPLETED';

export type ReviewDecision = 'APPROVED' | 'REJECTED' | 'REVISION_REQUIRED';

export interface InternshipHistoryItem {
  internshipId: number;
  academicPeriodId: number | null;
  courseCode: string | null;
  title: string | null;
  startDate: string | null;
  endDate: string | null;
  workingDays: number | null;
  status: InternshipStatus;
  reviewDecision: ReviewDecision | null;
  reviewMessage: string | null;
  reviewerEmail: string | null;
  reviewedAt: string | null;
  submittedAt: string;
}

const BASE = `${API_BASE_URL}/api/student/internships`;

export async function getInternshipHistory(): Promise<InternshipHistoryItem[]> {
  const res = await fetch(`${BASE}/history`, { headers: getAuthHeader() });
  return handleResponse(res);
}
