export interface StatusCountDTO {
  status: string;
  count: number;
}

export interface CourseCodeCountDTO {
  courseCode: string;
  count: number;
}

export interface InternshipStatisticsResponse {
  total: number;
  approvedCount: number;
  rejectedCount: number;
  completedCount: number;
  underReviewCount: number;
  draftCount: number;
  approvalRate: number;
  statusBreakdown: StatusCountDTO[];
  courseCodeBreakdown: CourseCodeCountDTO[];
  totalRuleViolations: number;
  internshipsWithViolations: number;
  complianceScore: number;
}

export interface StatisticsFilter {
  academicPeriodId: string;
  startDate: string;
  endDate: string;
}
