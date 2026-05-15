import { API_BASE_URL } from './api';
import type { AuditLog } from '../types/audit';

export async function getAuditLogs(token: string): Promise<AuditLog[]> {
  const response = await fetch(`${API_BASE_URL}/api/admin/audit-logs`, {
    headers: { 
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    }
  });
  
  if (!response.ok) {
    throw new Error('Failed to fetch audit logs');
  }
  
  return response.json();
}
