export interface StatusCountDTO {
  status: string;
  count: number;
}

export interface CourseCodeCountDTO {
  courseCode: string;
  count: number;
}

export interface RuleBreakdownDTO {
  ruleCode: string;
  count: number;
}

export interface DepartmentBreakdownDTO {
  department: string;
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
  lateSubmissionCount: number;
  lateSubmissionRate: number;
  ruleBreakdown: RuleBreakdownDTO[];
  departmentBreakdown: DepartmentBreakdownDTO[];
}

export interface StatisticsFilter {
  academicPeriodId: string;
  startDate: string;
  endDate: string;
}
