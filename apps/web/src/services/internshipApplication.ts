import { API_BASE_URL } from './api';
import type { InternshipApplication } from '../types/internship';

const TOKEN_KEY = 'iwms_token';

function authHeaders(): HeadersInit {
  return {
    Authorization: `Bearer ${localStorage.getItem(TOKEN_KEY) ?? ''}`,
  };
}

export async function getMyApplications(): Promise<InternshipApplication[]> {
  const res = await fetch(`${API_BASE_URL}/api/student/applications`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error('Failed to fetch applications');
  return res.json();
}
