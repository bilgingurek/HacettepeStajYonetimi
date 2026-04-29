export type EvaluationStatus = 'PENDING' | 'IN_REVIEW' | 'APPROVED' | 'NEEDS_REVISION' | 'REJECTED';

export type FinalDecision = 'APPROVE' | 'NEEDS_REVISION' | 'REJECT';

export type InternshipStatus = 
  | 'DRAFT' 
  | 'SUBMITTED' 
  | 'RULE_CHECK_FAILED' 
  | 'WAITING_COMPANY_CONFIRMATION' 
  | 'WAITING_DOCUMENTS'
  | 'UNDER_REVIEW'
  | 'PENDING_EVALUATION'
  | 'EVALUATION_IN_PROGRESS'
  | 'EVALUATION_COMPLETED'
  | 'REVISION_REQUIRED'
  | 'APPROVED'
  | 'REJECTED'
  | 'INVALIDATED'
  | 'COMPLETED';

export interface SupervisorEvaluationListItem {
  evaluationId: number;
  internshipId: number;
  studentName: string;
  studentNumber: string;
  studentEmail: string;
  internshipTitle: string;
  companyName: string;
  internshipStartDate: string;
  internshipEndDate: string;
  internshipStatus: InternshipStatus;
  evaluationStatus: EvaluationStatus;
  submissionDate?: string;
  lastUpdated: string;
  isSubmitted: boolean;
  isSigned: boolean;
}

export interface InternshipInfo {
  id: number;
  title: string;
  companyName: string;
  startDate: string;
  endDate: string;
  workingDays: number;
  internshipType: string;
  courseCode?: string;
}

export interface StudentInfo {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  studentNumber: string;
  department: string;
  classYear: number;
}

export interface InternshipReportInfo {
  id: number;
  originalFilename: string;
  documentType: string;
  fileSizeBytes: number;
  uploadedAt: string;
  downloadUrl: string;
}

export interface SupervisorEvaluationDetail {
  evaluationId: number;
  status: EvaluationStatus;
  surveyAnswers?: Record<string, any>;
  attendanceRating?: number;
  technicalCompetenceRating?: number;
  professionalBehaviorRating?: number;
  communicationRating?: number;
  reportQualityRating?: number;
  overallPerformanceRating?: number;
  supervisorComments?: string;
  finalDecision?: FinalDecision;
  isSigned: boolean;
  signedBy?: string;
  signedAt?: string;
  submittedAt?: string;
  createdAt: string;
  updatedAt: string;
  internship: InternshipInfo;
  student: StudentInfo;
  reports: InternshipReportInfo[];
}

export interface SaveEvaluationRequest {
  surveyAnswers?: Record<string, any>;
  attendanceRating?: number;
  technicalCompetenceRating?: number;
  professionalBehaviorRating?: number;
  communicationRating?: number;
  reportQualityRating?: number;
  overallPerformanceRating?: number;
  supervisorComments?: string;
  finalDecision?: FinalDecision;
}

export interface SignEvaluationRequest {
  signatureConfirmed: boolean;
  signedBy: string;
}