import { API_BASE_URL } from './api';
import type { FaqResponse, FaqUpsertRequest } from '../types/faq';

export async function getActiveFaqs(token: string): Promise<FaqResponse[]> {
  const res = await fetch(`${API_BASE_URL}/api/faqs`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error('serverError');
  return res.json();
}

export async function getFaqCategories(token: string): Promise<string[]> {
  const res = await fetch(`${API_BASE_URL}/api/faqs/categories`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error('serverError');
  return res.json();
}

function authHeaders(token: string) {
  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`,
  };
}

export async function getAdminFaqs(token: string): Promise<FaqResponse[]> {
  const res = await fetch(`${API_BASE_URL}/api/faqs/admin`, {
    headers: authHeaders(token),
  });
  if (!res.ok) throw new Error('serverError');
  return res.json();
}

export async function createFaq(token: string, data: FaqUpsertRequest): Promise<FaqResponse> {
  const res = await fetch(`${API_BASE_URL}/api/faqs`, {
    method: 'POST',
    headers: authHeaders(token),
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('serverError');
  return res.json();
}

export async function updateFaq(token: string, id: number, data: FaqUpsertRequest): Promise<FaqResponse> {
  const res = await fetch(`${API_BASE_URL}/api/faqs/${id}`, {
    method: 'PUT',
    headers: authHeaders(token),
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('serverError');
  return res.json();
}

export async function softDeleteFaq(token: string, id: number): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/faqs/${id}`, {
    method: 'DELETE',
    headers: authHeaders(token),
  });
  if (!res.ok) throw new Error('serverError');
}

export async function hardDeleteFaq(token: string, id: number): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/faqs/${id}/hard`, {
    method: 'DELETE',
    headers: authHeaders(token),
  });
  if (!res.ok) throw new Error('serverError');
}
