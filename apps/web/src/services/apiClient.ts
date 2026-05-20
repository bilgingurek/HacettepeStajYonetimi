export const TOKEN_KEY = 'iwms_token';

export function getAuthToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function authHeaders(extra?: HeadersInit): HeadersInit {
  const token = getAuthToken();
  const base: Record<string, string> = token ? { Authorization: `Bearer ${token}` } : {};
  if (extra) {
    return { ...base, ...(extra as Record<string, string>) };
  }
  return base;
}

export function jsonAuthHeaders(): HeadersInit {
  return authHeaders({ 'Content-Type': 'application/json' });
}
