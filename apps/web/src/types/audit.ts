export interface AuditLog {
  id: number;
  userId: number | null;
  email: string;
  actionType: string;
  targetEntity: string | null;
  targetId: string | null;
  details: string | null;
  ipAddress: string | null;
  status: 'SUCCESS' | 'FAILED';
  createdAt: string;
}
