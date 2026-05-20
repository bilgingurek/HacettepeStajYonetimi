import { API_BASE_URL } from './api';
import type {
  InternshipPeriod,
  CreateInternshipPeriodRequest,
  UpdateDeadlineRequest,
} from '../types/internship';

const TOKEN_KEY = 'iwms_token';

function authHeaders(): HeadersInit {
  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${localStorage.getItem(TOKEN_KEY) ?? ''}`,
  };
}

export async function getActivePeriods(): Promise<InternshipPeriod[]> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/periods/active`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error('Failed to fetch active periods');
  return res.json();
}

export async function getAllPeriods(): Promise<InternshipPeriod[]> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/periods`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error('Failed to fetch periods');
  return res.json();
}

export async function createPeriod(data: CreateInternshipPeriodRequest): Promise<InternshipPeriod> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/periods`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Failed to create period' }));
    throw new Error((err as { message?: string }).message ?? 'Failed to create period');
  }
  return res.json();
}

export async function updateDeadline(id: number, data: UpdateDeadlineRequest): Promise<InternshipPeriod> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/periods/${id}/deadline`, {
    method: 'PATCH',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Failed to update deadline' }));
    throw new Error((err as { message?: string }).message ?? 'Failed to update deadline');
  }
  return res.json();
}

export async function deactivatePeriod(id: number): Promise<InternshipPeriod> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/periods/${id}/deactivate`, {
    method: 'PATCH',
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error('Failed to deactivate period');
  return res.json();
}

export async function deletePeriod(id: number): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/periods/${id}`, {
    method: 'DELETE',
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error('Failed to delete period');
}
