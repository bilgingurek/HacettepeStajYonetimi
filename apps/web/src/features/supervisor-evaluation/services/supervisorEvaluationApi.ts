import { API_BASE_URL } from '../../../services/api';
import type { 
  SupervisorEvaluationListItem, 
  SupervisorEvaluationDetail, 
  SaveEvaluationRequest,
  SignEvaluationRequest,
  EvaluationStatus 
} from '../types';

export interface GetEvaluationsParams {
  status?: EvaluationStatus;
  page?: number;
  size?: number;
}

export interface PaginatedResponse<T> {
  content: T[];
  pageable: {
    sort: {
      empty: boolean;
      sorted: boolean;
      unsorted: boolean;
    };
    offset: number;
    pageSize: number;
    pageNumber: number;
    paged: boolean;
    unpaged: boolean;
  };
  last: boolean;
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  sort: {
    empty: boolean;
    sorted: boolean;
    unsorted: boolean;
  };
  numberOfElements: number;
  first: boolean;
  empty: boolean;
}

/**
 * Get paginated list of evaluations for current supervisor
 */
export async function getEvaluations(
  token: string,
  params?: GetEvaluationsParams
): Promise<PaginatedResponse<SupervisorEvaluationListItem>> {
  const searchParams = new URLSearchParams();
  
  if (params?.status) {
    searchParams.append('status', params.status);
  }
  if (params?.page !== undefined) {
    searchParams.append('page', params.page.toString());
  }
  if (params?.size !== undefined) {
    searchParams.append('size', params.size.toString());
  }

  const response = await fetch(`${API_BASE_URL}/api/supervisor/evaluations?${searchParams.toString()}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error(`Failed to fetch evaluations: ${response.statusText}`);
  }

  return response.json();
}

/**
 * Get detailed evaluation information for a specific internship
 */
export async function getEvaluationDetail(
  internshipId: number,
  token: string
): Promise<SupervisorEvaluationDetail> {
  const response = await fetch(`${API_BASE_URL}/api/supervisor/evaluations/${internshipId}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error(`Failed to fetch evaluation detail: ${response.statusText}`);
  }

  return response.json();
}

/**
 * Save evaluation draft
 */
export async function saveEvaluationDraft(
  internshipId: number,
  request: SaveEvaluationRequest,
  token: string
): Promise<SupervisorEvaluationDetail> {
  const response = await fetch(`${API_BASE_URL}/api/supervisor/evaluations/${internshipId}/draft`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    throw new Error(`Failed to save evaluation draft: ${response.statusText}`);
  }

  return response.json();
}

/**
 * Sign evaluation document
 */
export async function signEvaluation(
  internshipId: number,
  request: SignEvaluationRequest,
  token: string
): Promise<SupervisorEvaluationDetail> {
  const response = await fetch(`${API_BASE_URL}/api/supervisor/evaluations/${internshipId}/sign`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    throw new Error(`Failed to sign evaluation: ${response.statusText}`);
  }

  return response.json();
}

/**
 * Submit final evaluation
 */
export async function submitEvaluation(
  internshipId: number,
  token: string
): Promise<SupervisorEvaluationDetail> {
  const response = await fetch(`${API_BASE_URL}/api/supervisor/evaluations/${internshipId}/submit`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error(`Failed to submit evaluation: ${response.statusText}`);
  }

  return response.json();
}

/**
 * Download internship report
 */
export async function downloadReport(
  internshipId: number,
  reportId: number,
  token: string
): Promise<Blob> {
  const response = await fetch(`${API_BASE_URL}/api/supervisor/evaluations/${internshipId}/reports/${reportId}`, {
    method: 'GET',
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error(`Failed to download report: ${response.statusText}`);
  }

  return response.blob();
}