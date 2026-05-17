import { API_BASE_URL } from '../../../services/api';
import type {
  SurveyDetail,
  StudentSurveyDetail,
  SurveySummary,
  SurveyStatus,
  SurveyStatistics,
  SurveyQuestion,
  SurveyOption,
  CreateSurveyRequest,
  UpdateSurveyRequest,
  CreateQuestionRequest,
  SubmitSurveyRequest,
} from '../types/survey';

const TOKEN_KEY = 'iwms_token';

function authHeaders(): HeadersInit {
  const token = localStorage.getItem(TOKEN_KEY);
  return token ? { Authorization: `Bearer ${token}` } : {};
}

function jsonHeaders(): HeadersInit {
  return { 'Content-Type': 'application/json', ...authHeaders() };
}

async function handle<T>(res: Response): Promise<T> {
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body?.message ?? 'serverError');
  }
  if (res.status === 204) return undefined as T;
  const text = await res.text();
  if (!text) return undefined as T;
  return JSON.parse(text) as T;
}

const BASE = `${API_BASE_URL}/api`;

// ── Student ──────────────────────────────────────────────────────────────────

export const getSurveyStatus = (internshipId: number, academicPeriodId: number) =>
  fetch(
    `${BASE}/student/surveys/internship/${internshipId}/status?academicPeriodId=${academicPeriodId}`,
    { headers: authHeaders() }
  ).then(r => handle<SurveyStatus>(r));

export const getStudentSurvey = (surveyId: number, internshipId: number) =>
  fetch(`${BASE}/student/surveys/${surveyId}?internshipId=${internshipId}`, { headers: authHeaders() })
    .then(r => handle<StudentSurveyDetail>(r));

export const submitSurvey = (surveyId: number, internshipId: number, body: SubmitSurveyRequest) =>
  fetch(`${BASE}/student/surveys/${surveyId}/internship/${internshipId}/submit`, {
    method: 'POST',
    headers: jsonHeaders(),
    body: JSON.stringify(body),
  }).then(r => handle<void>(r));

// ── Admin: Surveys ───────────────────────────────────────────────────────────

export const listSurveys = () =>
  fetch(`${BASE}/admin/surveys`, { headers: authHeaders() })
    .then(r => handle<SurveySummary[]>(r));

export const createSurvey = (body: CreateSurveyRequest) =>
  fetch(`${BASE}/admin/surveys`, {
    method: 'POST',
    headers: jsonHeaders(),
    body: JSON.stringify(body),
  }).then(r => handle<SurveyDetail>(r));

export const getSurveyDetail = (surveyId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}`, { headers: authHeaders() })
    .then(r => handle<SurveyDetail>(r));

export const updateSurvey = (surveyId: number, body: UpdateSurveyRequest) =>
  fetch(`${BASE}/admin/surveys/${surveyId}`, {
    method: 'PUT',
    headers: jsonHeaders(),
    body: JSON.stringify(body),
  }).then(r => handle<SurveyDetail>(r));

export const deleteSurvey = (surveyId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}`, {
    method: 'DELETE',
    headers: authHeaders(),
  }).then(r => handle<void>(r));

// ── Admin: Questions ─────────────────────────────────────────────────────────

export const addQuestion = (surveyId: number, body: CreateQuestionRequest) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions`, {
    method: 'POST',
    headers: jsonHeaders(),
    body: JSON.stringify(body),
  }).then(r => handle<SurveyQuestion>(r));

export const updateQuestion = (surveyId: number, questionId: number, questionText: string) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}`, {
    method: 'PUT',
    headers: jsonHeaders(),
    body: JSON.stringify({ questionText }),
  }).then(r => handle<SurveyQuestion>(r));

export const archiveQuestion = (surveyId: number, questionId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}/archive`, {
    method: 'POST',
    headers: authHeaders(),
  }).then(r => handle<void>(r));

export const restoreQuestion = (surveyId: number, questionId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}/restore`, {
    method: 'POST',
    headers: authHeaders(),
  }).then(r => handle<void>(r));

export const deleteQuestion = (surveyId: number, questionId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}/hard-delete`, {
    method: 'DELETE',
    headers: authHeaders(),
  }).then(r => handle<void>(r));

export const moveQuestionUp = (surveyId: number, questionId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}/move-up`, {
    method: 'POST',
    headers: authHeaders(),
  }).then(r => handle<void>(r));

export const moveQuestionDown = (surveyId: number, questionId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}/move-down`, {
    method: 'POST',
    headers: authHeaders(),
  }).then(r => handle<void>(r));

// ── Admin: Options ───────────────────────────────────────────────────────────

export const addOption = (surveyId: number, questionId: number, text: string) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}/options`, {
    method: 'POST',
    headers: jsonHeaders(),
    body: JSON.stringify({ text }),
  }).then(r => handle<SurveyOption>(r));

export const deleteOption = (surveyId: number, questionId: number, optionId: number) =>
  fetch(`${BASE}/admin/surveys/${surveyId}/questions/${questionId}/options/${optionId}`, {
    method: 'DELETE',
    headers: authHeaders(),
  }).then(r => handle<void>(r));

// ── Statistics ───────────────────────────────────────────────────────────────

export const getSurveyStatistics = (surveyId: number, academicPeriodId?: number) => {
  const params = academicPeriodId ? `?academicPeriodId=${academicPeriodId}` : '';
  return fetch(`${BASE}/surveys/statistics/${surveyId}${params}`, { headers: authHeaders() })
    .then(r => handle<SurveyStatistics>(r));
};
