import { API_BASE_URL } from '../../services/api';
import type { InternshipStatisticsResponse, StatisticsFilter } from './types';

const TOKEN_KEY = 'iwms_token';

function authHeaders(): HeadersInit {
  const token = localStorage.getItem(TOKEN_KEY);
  return token
    ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' }
    : { 'Content-Type': 'application/json' };
}

export async function getInternshipStatistics(
  filter: Partial<StatisticsFilter>
): Promise<InternshipStatisticsResponse> {
  const params = new URLSearchParams();
  if (filter.academicPeriodId) params.set('academicPeriodId', filter.academicPeriodId);
  if (filter.startDate) params.set('startDate', filter.startDate);
  if (filter.endDate) params.set('endDate', filter.endDate);

  const url = `${API_BASE_URL}/api/coordinator/statistics${params.toString() ? `?${params}` : ''}`;
  const res = await fetch(url, { headers: authHeaders() });
  if (!res.ok) throw new Error((await res.json().catch(() => ({}))).message ?? 'serverError');
  return res.json();
}

export function exportStatisticsToCsv(data: InternshipStatisticsResponse): void {
  const rows: string[][] = [
    ['Metric', 'Value'],
    ['Total Internships', String(data.total)],
    ['Approved', String(data.approvedCount)],
    ['Rejected', String(data.rejectedCount)],
    ['Completed', String(data.completedCount)],
    ['Under Review', String(data.underReviewCount)],
    ['Drafts', String(data.draftCount)],
    ['Approval Rate (%)', String(data.approvalRate)],
    ['Compliance Score (%)', String(data.complianceScore)],
    ['Total Rule Violations', String(data.totalRuleViolations)],
    ['Apps with Violations', String(data.internshipsWithViolations)],
    [],
    ['Course Code', 'Count'],
    ...data.courseCodeBreakdown.map((r) => [r.courseCode, String(r.count)]),
    [],
    ['Status', 'Count'],
    ...data.statusBreakdown.map((r) => [r.status, String(r.count)]),
  ];

  const csv = rows.map((r) => r.join(',')).join('\n');
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `internship-statistics-${new Date().toISOString().slice(0, 10)}.csv`;
  a.click();
  URL.revokeObjectURL(url);
}
