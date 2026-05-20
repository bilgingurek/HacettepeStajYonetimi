import { API_BASE_URL } from '../../services/api';
import { jsonAuthHeaders as authHeaders } from '../../services/apiClient';
import type { RuleConfig, RuleResultItem, UpdateRuleConfigRequest } from './types';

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
