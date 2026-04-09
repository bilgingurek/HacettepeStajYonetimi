// ─── Domain Roles ─────────────────────────────────────────────────────────────

export type UserManagementRole =
    | 'STUDENT'
    | 'COORDINATOR'
    | 'ADMIN'
    | 'TEACHING_ASSISTANT'
    | 'SUPERVISOR';

// ─── Enums ────────────────────────────────────────────────────────────────────

export type MandatoryInternshipEligibilityStatus =
    | 'ELIGIBLE'
    | 'NOT_ELIGIBLE'
    | 'BLOCKED';

export type ProgramType = 'NORMAL' | 'DOUBLE_MAJOR' | 'MINOR';

// ─── Role-specific field shapes ────────────────────────────────────────────────

export interface StudentFields {
    studentNumber: string;
    department: string;
    classYear: number;
    programType: ProgramType;
    mandatoryInternshipEligibilityStatus: MandatoryInternshipEligibilityStatus;
}

export interface CoordinatorFields {
    department: string;
}

export interface TeachingAssistantFields {
    department: string;
}

// ─── Create User Request ───────────────────────────────────────────────────────

export interface CreateUserRequest {
    firstName: string;
    lastName: string;
    email: string;
    role: UserManagementRole;
    // Role-specific — only the relevant block is sent
    studentFields?: StudentFields;
    coordinatorFields?: CoordinatorFields;
    teachingAssistantFields?: TeachingAssistantFields;
}

// ─── Bulk Upload ───────────────────────────────────────────────────────────────

export interface BulkUploadResult {
    importedCount: number;
    errors: BulkUploadError[];
}

export interface BulkUploadError {
    row: number;
    field: string;
    message: string;
}

// ─── Form Values (flat — controller transforms before API call) ────────────────

export interface SingleUserFormValues {
    firstName: string;
    lastName: string;
    email: string;
    role: UserManagementRole | '';
    // Student
    studentNumber: string;
    department: string;
    classYear: string;
    programType: ProgramType | '';
    mandatoryInternshipEligibilityStatus: MandatoryInternshipEligibilityStatus | '';
}
