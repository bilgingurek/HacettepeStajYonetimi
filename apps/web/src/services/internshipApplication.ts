import { API_BASE_URL } from './api';
import { authHeaders } from './apiClient';
import type { InternshipApplication } from '../types/internship';

export async function getMyApplications(): Promise<InternshipApplication[]> {
  const res = await fetch(`${API_BASE_URL}/api/student/applications`, {
    headers: authHeaders(),
  });
  if (!res.ok) throw new Error('Failed to fetch applications');
  return res.json();
}
