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

export interface ApplicationSummary {
  internshipId: number;
  studentName: string;
  studentNumber: string;
  studentEmail: string;
  studentUserId: number;
  courseCode: string | null;
  status: InternshipStatus;
  title: string | null;
  submittedAt: string;
}

export interface ApplicationDetail {
  internshipId: number;
  studentName: string;
  studentNumber: string;
  studentEmail: string;
  studentUserId: number;
  courseCode: string | null;
  status: InternshipStatus;
  title: string | null;
  startDate: string | null;
  endDate: string | null;
  workingDays: number | null;
  supervisorEmail: string | null;
  supervisorName: string | null;
  companyName: string | null;
  reportUploaded: boolean;
  reportFileName: string | null;
  resultUploaded: boolean;
  resultFileName: string | null;
  submittedAt: string;
  reviewerEmail: string | null;
  reviewDecision: ReviewDecision | null;
  reviewMessage: string | null;
  reviewedAt: string | null;
}

const BASE = `${API_BASE_URL}/api/review/internship-applications`;

export interface PagedApplications {
  content: ApplicationSummary[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface ListApplicationsParams {
  page?: number;
  size?: number;
  status?: InternshipStatus[];
  search?: string;
}

export async function listApplications(
  params: ListApplicationsParams = {},
): Promise<PagedApplications> {
  const qs = new URLSearchParams();
  qs.set('page', String(params.page ?? 0));
  qs.set('size', String(params.size ?? 20));
  if (params.search && params.search.trim()) qs.set('search', params.search.trim());
  if (params.status && params.status.length > 0) {
    params.status.forEach((s) => qs.append('status', s));
  }
  const res = await fetch(`${BASE}?${qs.toString()}`, { headers: getAuthHeader() });
  return handleResponse(res);
}

export async function getApplicationDetail(id: number): Promise<ApplicationDetail> {
  const res = await fetch(`${BASE}/${id}`, { headers: getAuthHeader() });
  return handleResponse(res);
}

export async function submitReview(
  id: number,
  decision: ReviewDecision,
  message: string,
): Promise<ApplicationDetail> {
  const res = await fetch(`${BASE}/${id}/review`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
    body: JSON.stringify({ decision, message }),
  });
  return handleResponse(res);
}

export async function openReviewDocument(
  internshipId: number,
  type: 'REPORT' | 'RESULT',
): Promise<void> {
  const newTab = window.open('', '_blank');
  if (!newTab) return;
  try {
    const res = await fetch(`${BASE}/${internshipId}/documents/${type}/download`, {
      headers: getAuthHeader(),
    });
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
