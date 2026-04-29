import { API_BASE_URL } from '../../services/api';
import type { CompanyDTO, CompanyInternshipDTO } from './types';

const TOKEN_KEY = 'iwms_token';

function authHeaders(): HeadersInit {
  const token = localStorage.getItem(TOKEN_KEY);
  return token
    ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' }
    : { 'Content-Type': 'application/json' };
}

export async function getCompanies(): Promise<CompanyDTO[]> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/companies`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({}))).message ?? 'serverError');
  return res.json();
}

export async function getCompany(id: number): Promise<CompanyDTO> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/companies/${id}`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({}))).message ?? 'serverError');
  return res.json();
}

export async function getCompanyInternships(id: number): Promise<CompanyInternshipDTO[]> {
  const res = await fetch(`${API_BASE_URL}/api/coordinator/companies/${id}/internships`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({}))).message ?? 'serverError');
  return res.json();
}
