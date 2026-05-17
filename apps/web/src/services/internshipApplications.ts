import { API_BASE_URL } from './api';

const TOKEN_KEY = 'iwms_token';

function getAuthHeader(): HeadersInit {
  const token = localStorage.getItem(TOKEN_KEY);
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export type CourseCode = 'BBM325' | 'BBM425';
export type EligibilityStatus = 'ELIGIBLE' | 'NOT_ELIGIBLE' | 'BLOCKED';

export interface InternshipOverviewResponse {
  mandatoryEligibilityStatus: EligibilityStatus;
  completedCourses: CourseCode[];
}

export interface InternshipDraftResponse {
  internshipId: number;
  courseCode: CourseCode;
  status: string;
}

export interface InternshipDetailsResponse {
  internshipId: number;
  courseCode: CourseCode;
  status: string;
  title: string | null;
  startDate: string | null; // YYYY-MM-DD
  endDate: string | null; // YYYY-MM-DD
  workingDays: number | null;
  supervisorEmail: string | null;
  supervisorName: string | null;
  companyName: string | null;
  reportUploaded: boolean;
  reportFileName: string | null;
  resultUploaded: boolean;
  resultFileName: string | null;
  deadlinePassed: boolean;
  ruleEvaluationSummary?: {
    phase: string;
    results: Array<{
      ruleCode: string;
      ruleName: string;
      phase: string;
      status: 'PASSED' | 'FAILED' | 'SKIPPED' | 'ERROR';
      severity: 'BLOCKING' | 'WARNING' | 'INFO';
      message: string;
    }>;
    hasBlockingFailure: boolean;
    hasWarnings: boolean;
  } | null;
}

export async function getInternshipOverview(): Promise<InternshipOverviewResponse> {
  const res = await fetch(`${API_BASE_URL}/api/student/internship-applications/overview`, {
    headers: {
      ...getAuthHeader(),
    },
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export async function createOrGetDraft(courseCode: CourseCode): Promise<InternshipDraftResponse> {
  const url = new URL(`${API_BASE_URL}/api/student/internship-applications/draft`);
  url.searchParams.set('courseCode', courseCode);

  const res = await fetch(url.toString(), {
    method: 'POST',
    headers: {
      ...getAuthHeader(),
    },
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export async function getInternshipDetails(internshipId: number): Promise<InternshipDetailsResponse> {
  const res = await fetch(`${API_BASE_URL}/api/student/internship-applications/${internshipId}`, {
    headers: {
      ...getAuthHeader(),
    },
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export async function updateInternshipDetails(internshipId: number, data: {
  title: string;
  startDate: string;
  endDate: string;
  workingDays: number;
  supervisorEmail: string;
  supervisorName: string;
  companyName: string;
}): Promise<InternshipDetailsResponse> {
  const res = await fetch(`${API_BASE_URL}/api/student/internship-applications/${internshipId}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      ...getAuthHeader(),
    },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export async function uploadInternshipDocument(internshipId: number, type: 'REPORT' | 'RESULT', file: File): Promise<InternshipDetailsResponse> {
  const form = new FormData();
  form.append('file', file);

  const res = await fetch(`${API_BASE_URL}/api/student/internship-applications/${internshipId}/documents/${type}`, {
    method: 'POST',
    headers: {
      ...getAuthHeader(),
    },
    body: form,
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export async function submitInternshipDocuments(internshipId: number, data: {
  disclaimerAccepted: boolean;
  reportIsEnglish: boolean;
}): Promise<InternshipDetailsResponse> {
  const res = await fetch(`${API_BASE_URL}/api/student/internship-applications/${internshipId}/submit`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...getAuthHeader(),
    },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export function getDocumentViewUrl(internshipId: number, type: 'REPORT' | 'RESULT'): string {
  return `${API_BASE_URL}/api/student/internship-applications/${internshipId}/documents/${type}/download`;
}

export async function openInternshipDocument(internshipId: number, type: 'REPORT' | 'RESULT'): Promise<void> {
  // Open the window BEFORE the async operation to avoid popup blockers
  const newTab = window.open('', '_blank');
  if (!newTab) return; // Popup was blocked

  try {
    const res = await fetch(getDocumentViewUrl(internshipId, type), {
      headers: { ...getAuthHeader() },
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

export async function deleteInternshipDocument(internshipId: number, type: 'REPORT' | 'RESULT'): Promise<InternshipDetailsResponse> {
  const res = await fetch(`${API_BASE_URL}/api/student/internship-applications/${internshipId}/documents/${type}`, {
    method: 'DELETE',
    headers: { ...getAuthHeader() },
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}


