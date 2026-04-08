import { API_BASE_URL } from './api';
import type { AuthResponse, LoginRequest } from '../types/auth';

export async function login(data: LoginRequest): Promise<AuthResponse> {
  const res = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });

  if (res.status === 401) {
    throw new Error('invalidCredentials');
  }

  if (res.status === 403) {
    const body = await res.json().catch(() => ({ message: '' }));
    if (body.message === 'accountPendingSetup') {
      throw new Error('accountPendingSetup');
    }
    throw new Error('accountNotActive');
  }

  if (!res.ok) {
    throw new Error('serverError');
  }

  return res.json();
}

export async function initiateLogin(email: string): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/auth/initiate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email }),
  });
  if (!res.ok) throw new Error('serverError');
}

export async function setPassword(
  token: string,
  password: string,
  passwordConfirm: string,
): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/auth/set-password`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ token, password, passwordConfirm }),
  });
  if (res.status === 400) throw new Error('invalidToken');
  if (!res.ok) throw new Error('serverError');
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
