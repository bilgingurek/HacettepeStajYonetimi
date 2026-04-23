// Extended types for the Final Review / Submission flow
// Re-exports + extends the existing internshipApplications service types

export type { InternshipDetailsResponse, InternshipDraftResponse, InternshipOverviewResponse, CourseCode } from '../../services/internshipApplications';

export interface RuleResultItem {
  ruleCode: string;
  ruleName: string;
  phase: string;
  status: 'PASSED' | 'FAILED' | 'SKIPPED' | 'ERROR';
  severity: 'BLOCKING' | 'WARNING' | 'INFO';
  message: string;
}

export interface RuleEvaluationSummary {
  phase: string;
  results: RuleResultItem[];
  hasBlockingFailure: boolean;
  hasWarnings: boolean;
}
