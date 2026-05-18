import { API_BASE_URL } from '../../services/api';
import type {
  CompanyDTO,
  CompanyInternshipDTO,
  CompanySectorDTO,
  CreateCompanyRequest,
  CreateCompanySectorRequest,
  UpdateCompanyRequest,
  UpdateCompanySectorRequest,
} from './types';

const TOKEN_KEY = 'iwms_token';

function authHeaders(): HeadersInit {
  const token = localStorage.getItem(TOKEN_KEY);
  return token
    ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' }
    : { 'Content-Type': 'application/json' };
}

async function readErrorMessage(res: Response): Promise<string> {
  const fallback = 'serverError';
  const body = await res.json().catch(() => null);
  if (body && typeof body === 'object') {
    const maybeMessage = (body as { message?: unknown; error?: unknown }).message ?? (body as { error?: unknown }).error;
    if (typeof maybeMessage === 'string' && maybeMessage.trim()) {
      return maybeMessage;
    }
  }
  return fallback;
}

async function handleResponse<T>(res: Response): Promise<T> {
  if (!res.ok) throw new Error(await readErrorMessage(res));
  return res.json();
}

const BASE = `${API_BASE_URL}/api/coordinator/companies`;
const SECTORS_BASE = `${API_BASE_URL}/api/coordinator/company-sectors`;

export async function getCompanies(): Promise<CompanyDTO[]> {
  const res = await fetch(BASE, { headers: authHeaders() });
  return handleResponse(res);
}

export async function getAllCompanies(): Promise<CompanyDTO[]> {
  const res = await fetch(`${BASE}/all`, { headers: authHeaders() });
  return handleResponse(res);
}

export async function getCompany(id: number): Promise<CompanyDTO> {
  const res = await fetch(`${BASE}/${id}`, { headers: authHeaders() });
  return handleResponse(res);
}

export async function getCompanyInternships(id: number): Promise<CompanyInternshipDTO[]> {
  const res = await fetch(`${BASE}/${id}/internships`, { headers: authHeaders() });
  return handleResponse(res);
}

export async function createCompany(data: CreateCompanyRequest): Promise<CompanyDTO> {
  const res = await fetch(BASE, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  return handleResponse(res);
}

export async function updateCompany(id: number, data: UpdateCompanyRequest): Promise<CompanyDTO> {
  const res = await fetch(`${BASE}/${id}`, {
    method: 'PUT',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  return handleResponse(res);
}

export async function changeCompanyStatus(id: number, newStatus: string): Promise<CompanyDTO> {
  const res = await fetch(`${BASE}/${id}/status`, {
    method: 'PATCH',
    headers: authHeaders(),
    body: JSON.stringify({ newStatus }),
  });
  return handleResponse(res);
}

export async function archiveCompany(id: number): Promise<void> {
  const res = await fetch(`${BASE}/${id}`, {
    method: 'DELETE',
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error(await readErrorMessage(res));
}

export async function deleteCompany(id: number): Promise<void> {
  const res = await fetch(`${BASE}/${id}/hard`, {
    method: 'DELETE',
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error(await readErrorMessage(res));
}

export async function getCompanySectors(): Promise<CompanySectorDTO[]> {
  const res = await fetch(SECTORS_BASE, { headers: authHeaders() });
  return handleResponse(res);
}

export async function getAllCompanySectors(): Promise<CompanySectorDTO[]> {
  const res = await fetch(`${SECTORS_BASE}/all`, { headers: authHeaders() });
  return handleResponse(res);
}

export async function createCompanySector(data: CreateCompanySectorRequest): Promise<CompanySectorDTO> {
  const res = await fetch(SECTORS_BASE, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  return handleResponse(res);
}

export async function updateCompanySector(id: number, data: UpdateCompanySectorRequest): Promise<CompanySectorDTO> {
  const res = await fetch(`${SECTORS_BASE}/${id}`, {
    method: 'PUT',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  return handleResponse(res);
}

export async function archiveCompanySector(id: number): Promise<void> {
  const res = await fetch(`${SECTORS_BASE}/${id}`, {
    method: 'DELETE',
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error(await readErrorMessage(res));
}
