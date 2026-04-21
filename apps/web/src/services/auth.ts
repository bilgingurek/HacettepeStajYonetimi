import { API_BASE_URL } from './api';
import type { AuthResponse, LoginRequest } from '../types/auth';

/**
 * Üni-İçi Giriş (Öğrenci, Akademisyen, TA, Admin)
 */
export async function login(data: LoginRequest): Promise<AuthResponse> {
  const res = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });

  if (res.status === 401 || res.status === 403) {
    const body = await res.json().catch(() => ({ message: '' }));
    
    // Backend'den gelen spesifik hata mesajlarına göre UI'ı yönlendiriyoruz
    if (body.message === 'accountPendingSetup') {
      throw new Error('accountPendingSetup');
    }
    if (body.message === 'Invalid credentials' || body.message === 'Invalid email or password') {
      throw new Error('invalidCredentials');
    }
    throw new Error(body.message || 'accessDenied');
  }

  if (!res.ok) throw new Error('serverError');
  return res.json();
}

/**
 * İlk Giriş Aktivasyonu / Şifremi Unuttum Başlatma
 */
export async function initiateLogin(email: string): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/auth/initiate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email }),
  });
  if (!res.ok) throw new Error('serverError');
}

/**
 * Yeni Şifre Belirleme
 */
export async function setPassword(token: string, password: string, passwordConfirm: string): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/auth/set-password`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ token, password, passwordConfirm }),
  });
  if (res.status === 400) throw new Error('invalidToken');
  if (!res.ok) throw new Error('serverError');
}

/**
 * Mevcut Oturum Bilgilerini Çekme (Refresh/App Load)
 */
export async function me(token: string): Promise<AuthResponse> {
  const res = await fetch(`${API_BASE_URL}/api/auth/me`, {
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!res.ok) {
    throw new Error('sessionExpired');
  }

  return res.json();
}
/**
 * --- SUPERVISOR AKIŞI ---
 */

// Aşama 1: OTP Kod Talebi
export async function requestSupervisorCode(email: string): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/api/auth/supervisor/request-code`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email }),
  });

  if (!res.ok) {
    const errorData = await res.json().catch(() => ({}));
    // Backend'den gelen "3-month access ended" gibi hataları UI'a pasla
    throw new Error(errorData.message || 'failedToRequestCode');
  }
}

// Aşama 2: OTP ile Giriş
export async function supervisorLogin(email: string, verificationCode: string): Promise<AuthResponse> {
  const res = await fetch(`${API_BASE_URL}/api/auth/supervisor/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, verificationCode }),
  });

  if (!res.ok) {
    const errorData = await res.json().catch(() => ({}));
    // "Code has expired" veya "Invalid code" hataları burada yakalanır
    throw new Error(errorData.message || 'invalidCode');
  }

  return res.json();
}

/**
 * Güvenli Çıkış (Backend Blacklist Entegrasyonu)
 */
export async function logout(token: string): Promise<void> {
  await fetch(`${API_BASE_URL}/api/auth/logout`, {
    method: 'POST',
    headers: { 
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}` 
    },
  }).catch(() => {
    // Sunucu kapalı olsa bile logout işlemi frontend'de devam etmeli
    console.warn('Backend logout failed, continuing with local cleanup.');
  });
}