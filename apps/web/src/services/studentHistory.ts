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

export interface InternshipHistoryDetail {
  internshipId: number;
  academicPeriodId: number | null;
  courseCode: string | null;
  title: string | null;
  startDate: string | null;
  endDate: string | null;
  workingDays: number | null;
  status: InternshipStatus;
  companyName: string | null;
  supervisorName: string | null;
  supervisorEmail: string | null;
  reportUploaded: boolean;
  reportFileName: string | null;
  resultUploaded: boolean;
  resultFileName: string | null;
  submittedAt: string;
  reviewDecision: ReviewDecision | null;
  reviewMessage: string | null;
  reviewerEmail: string | null;
  reviewedAt: string | null;
}

const BASE = `${API_BASE_URL}/api/student/internships`;
const STUDENT_APPLICATIONS_BASE = `${API_BASE_URL}/api/student/internship-applications`;

export async function getInternshipHistory(): Promise<InternshipHistoryItem[]> {
  const res = await fetch(`${BASE}/history`, { headers: getAuthHeader() });
  return handleResponse(res);
}

export async function getInternshipHistoryDetail(id: number): Promise<InternshipHistoryDetail> {
  const res = await fetch(`${BASE}/history/${id}`, { headers: getAuthHeader() });
  return handleResponse(res);
}

/**
 * Opens the student's own internship document (REPORT or RESULT) inline
 * via the existing student application download endpoint, which already
 * enforces ownership. Used by the history detail page.
 */
export async function openHistoryDocument(
  internshipId: number,
  type: 'REPORT' | 'RESULT',
): Promise<void> {
  const newTab = window.open('', '_blank');
  if (!newTab) return;
  try {
    const res = await fetch(
      `${STUDENT_APPLICATIONS_BASE}/${internshipId}/documents/${type}/download`,
      { headers: getAuthHeader() },
    );
    if (!res.ok) {
      newTab.close();
      throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
    }
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    newTab.location.href = url;
    setTimeout(() => URL.revokeObjectURL(url), 10_000);
  } catch (e) {
    newTab.close();
    throw e;
  }
}
