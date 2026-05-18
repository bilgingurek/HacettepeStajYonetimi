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

export interface SupervisorApplicationSummary {
  internshipId: number;
  studentName: string;
  studentNumber: string;
  studentEmail: string;
  courseCode: string | null;
  status: InternshipStatus;
  title: string | null;
  submittedAt: string;
}

export interface SupervisorApplicationDetail {
  internshipId: number;
  studentName: string;
  studentNumber: string;
  studentEmail: string;
  courseCode: string | null;
  status: InternshipStatus;
  title: string | null;
  startDate: string | null;
  endDate: string | null;
  workingDays: number | null;
  companyName: string | null;
  supervisorEmail: string | null;
  supervisorName: string | null;
  reportUploaded: boolean;
  reportFileName: string | null;
  resultUploaded: boolean;
  resultFileName: string | null;
  submittedAt: string;
  evaluationId: number | null;
  evaluationSupervisorEmail: string | null;
  evaluationTechnicalSkills: number | null;
  evaluationCommunication: number | null;
  evaluationPunctuality: number | null;
  evaluationOverallPerformance: number | null;
  evaluationComments: string | null;
  evaluationSignedAt: string | null;
}

export interface SupervisorEvaluationPayload {
  technicalSkills: number;
  communication: number;
  punctuality: number;
  overallPerformance: number;
  comments: string;
}

const BASE = `${API_BASE_URL}/api/supervisor/internship-evaluations`;

export async function listSupervisorApplications(): Promise<SupervisorApplicationSummary[]> {
  const res = await fetch(BASE, { headers: getAuthHeader() });
  return handleResponse(res);
}

export async function getSupervisorApplicationDetail(id: number): Promise<SupervisorApplicationDetail> {
  const res = await fetch(`${BASE}/${id}`, { headers: getAuthHeader() });
  return handleResponse(res);
}

export async function submitSupervisorEvaluation(
  id: number,
  payload: SupervisorEvaluationPayload,
): Promise<SupervisorApplicationDetail> {
  const res = await fetch(`${BASE}/${id}/evaluate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getAuthHeader() },
    body: JSON.stringify(payload),
  });
  return handleResponse(res);
}

export async function openSupervisorDocument(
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
