import { API_BASE_URL } from './api';
import type { AuthResponse, LoginRequest } from '../types/auth';

export async function login(data: LoginRequest): Promise<AuthResponse> {
  const res = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });

  if (res.status === 401 || res.status === 403) {
    throw new Error('invalidCredentials');
  }

  if (!res.ok) {
    throw new Error('serverError');
  }

  return res.json();
}

export async function me(token: string): Promise<AuthResponse> {
  const res = await fetch(`${API_BASE_URL}/api/auth/me`, {
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!res.ok) {
    throw new Error('sessionExpired');
  }

  return res.json();
}
