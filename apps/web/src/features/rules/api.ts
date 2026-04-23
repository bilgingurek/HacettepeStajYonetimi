import { API_BASE_URL } from '../../services/api';
import type { RuleConfig, RuleResultItem, UpdateRuleConfigRequest } from './types';

const TOKEN_KEY = 'iwms_token';

function authHeaders(): HeadersInit {
  const token = localStorage.getItem(TOKEN_KEY);
  return token ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' } : { 'Content-Type': 'application/json' };
}

export async function getRuleConfigs(): Promise<RuleConfig[]> {
  const res = await fetch(`${API_BASE_URL}/api/rules/configs`, { headers: authHeaders() });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export async function updateRuleConfig(id: number, data: UpdateRuleConfigRequest): Promise<RuleConfig> {
  const res = await fetch(`${API_BASE_URL}/api/rules/configs/${id}`, {
    method: 'PUT',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}

export async function getInternshipRuleEvaluations(internshipId: number): Promise<RuleResultItem[]> {
  const res = await fetch(`${API_BASE_URL}/api/rules/evaluations/${internshipId}`, { headers: authHeaders() });
  if (!res.ok) throw new Error((await res.json().catch(() => ({})))?.message ?? 'serverError');
  return res.json();
}
