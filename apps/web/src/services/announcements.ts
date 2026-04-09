import { API_BASE_URL } from './api';

export interface AnnouncementResponse {
  id: number;
  title: string;
  content: string;
  companyName: string | null;
  applicationDeadline: string | null;
  createdById: number;
  createdByFullName: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateAnnouncementRequest {
  title: string;
  content: string;
  companyName?: string;
  applicationDeadline?: string;
}

export async function getActiveAnnouncements(token: string): Promise<AnnouncementResponse[]> {
  const res = await fetch(`${API_BASE_URL}/api/internship-announcements`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error('Failed to fetch announcements');
  return res.json();
}

export async function getAdminAnnouncements(token: string): Promise<AnnouncementResponse[]> {
  const res = await fetch(`${API_BASE_URL}/api/internship-announcements/admin`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error('Failed to fetch announcements');
  return res.json();
}

export async function createAnnouncement(
  token: string,
  data: CreateAnnouncementRequest,
): Promise<AnnouncementResponse> {
  const res = await fetch(`${API_BASE_URL}/api/internship-announcements`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Failed to create announcement');
  return res.json();
}

export async function deactivateAnnouncement(
  token: string,
  id: number,
): Promise<AnnouncementResponse> {
  const res = await fetch(`${API_BASE_URL}/api/internship-announcements/${id}/deactivate`, {
    method: 'PATCH',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error('Failed to deactivate announcement');
  return res.json();
}
