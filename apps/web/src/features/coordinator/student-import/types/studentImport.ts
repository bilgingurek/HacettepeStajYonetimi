// ─── Domain Roles ─────────────────────────────────────────────────────────────

export type UserManagementRole =
    | 'STUDENT'
    | 'COORDINATOR'
    | 'ADMIN'
    | 'TEACHING_ASSISTANT'
    | 'SUPERVISOR';

export const ALL_ROLES: UserManagementRole[] = [
    'STUDENT',
    'COORDINATOR',
    'ADMIN',
    'TEACHING_ASSISTANT',
    'SUPERVISOR',
];

export const STUDENT_ONLY_ROLES: UserManagementRole[] = ['STUDENT'];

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

// ─── Create User Request (frontend internal model) ────────────────────────────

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

// ─── API Wire Shapes ──────────────────────────────────────────────────────────
//
// These match the actual JSON bodies accepted / returned by the backend.
//

/** POST /api/coordinator/students/create  (STUDENT only) */
export interface CreateStudentApiRequest {
    firstName: string;
    lastName: string;
    email: string;
    studentNumber: string;
    department: string;
    classYear: number;
    programType?: string;
    mandatoryInternshipEligibilityStatus: string;
}

/** POST /api/coordinator/users/create  (COORDINATOR | SUPERVISOR | TEACHING_ASSISTANT) */
export interface CreateGenericUserApiRequest {
    firstName: string;
    lastName: string;
    email: string;
    role: UserManagementRole;
    department?: string;
}

export interface CreateStudentApiResponse {
    userId: number;
    email: string;
    firstName: string;
    lastName: string;
    studentNumber: string;
    message: string;
}

export interface CreateUserApiResponse {
    userId: number;
    email: string;
    firstName: string;
    lastName: string;
    role: string;
    message: string;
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

// ─── User Listing ─────────────────────────────────────────────────────────────

export interface UserListItem {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    roles: string[];
    accountStatus: string;
    enabled: boolean;
    createdAt: string;
    studentNumber: string | null;
    department: string | null;
}

export interface UserListResponse {
    content: UserListItem[];
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
}

export interface UserStats {
    totalUsers: number;
    activeStudents: number;
    pendingSetup: number;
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
