export type InternshipSemester = 'FALL' | 'SPRING' | 'SUMMER';

export type InternshipStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'RULE_CHECK_FAILED'
  | 'WAITING_COMPANY_CONFIRMATION'
  | 'WAITING_DOCUMENTS'
  | 'UNDER_REVIEW'
  | 'REVISION_REQUIRED'
  | 'APPROVED'
  | 'REJECTED'
  | 'INVALIDATED'
  | 'COMPLETED';

export interface InternshipPeriod {
  id: number;
  academicYear: string;
  semester: InternshipSemester;
  submissionStartDate: string;
  submissionDeadline: string;
  description: string | null;
  isActive: boolean;
  createdById: number;
  createdByFullName: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateInternshipPeriodRequest {
  academicYear: string;
  semester: InternshipSemester;
  submissionStartDate: string;
  submissionDeadline: string;
  description?: string;
}

export interface UpdateDeadlineRequest {
  submissionStartDate: string;
  submissionDeadline: string;
  description?: string;
}

export interface InternshipApplication {
  id: number;
  internshipType: string;
  courseCode: string | null;
  title: string | null;
  startDate: string | null;
  endDate: string | null;
  workingDays: number | null;
  currentStatus: InternshipStatus;
  periodId: number | null;
  periodLabel: string | null;
  submissionDeadline: string | null;
  createdAt: string;
  updatedAt: string;
}
