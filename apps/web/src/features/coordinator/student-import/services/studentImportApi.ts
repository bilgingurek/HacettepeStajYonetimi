import { API_BASE_URL } from '../../../../services/api';
import type {
    BulkUploadResult,
    CreateUserRequest,
    CreateStudentApiRequest,
    CreateGenericUserApiRequest,
    UserListResponse,
    UserStats,
} from '../types/studentImport';

// ─── Helper: shared error handling ────────────────────────────────────────────

async function handleApiError(res: Response): Promise<never> {
    const err = await res.json().catch(() => ({ message: 'serverError' }));
    if (res.status === 409) throw new Error(err.message ?? 'duplicateError');
    if (res.status === 400) throw new Error(err.message ?? 'validationError');
    throw new Error('serverError');
}

// ─── Single User Create ────────────────────────────────────────────────────────
//
// Routes to two separate endpoints based on the requested role:
//   STUDENT               → POST /api/coordinator/students/create
//   COORDINATOR | SUPERVISOR | TEACHING_ASSISTANT
//                         → POST /api/coordinator/users/create
//   ADMIN                 → rejected client-side (not allowed from this UI)
//

export async function createUser(
    data: CreateUserRequest,
    token: string
): Promise<void> {
    if (data.role === 'ADMIN') {
        throw new Error('adminNotAllowed');
    }

    const headers = {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
    };

    if (data.role === 'STUDENT') {
        const body: CreateStudentApiRequest = {
            firstName: data.firstName,
            lastName: data.lastName,
            email: data.email,
            studentNumber: data.studentFields?.studentNumber ?? '',
            department: data.studentFields?.department ?? '',
            classYear: data.studentFields?.classYear ?? 1,
            programType: data.studentFields?.programType,
            mandatoryInternshipEligibilityStatus:
                data.studentFields?.mandatoryInternshipEligibilityStatus ?? 'ELIGIBLE',
        };

        const res = await fetch(`${API_BASE_URL}/api/coordinator/students/create`, {
            method: 'POST',
            headers,
            body: JSON.stringify(body),
        });

        if (!res.ok) await handleApiError(res);
        return;
    }

    // COORDINATOR | SUPERVISOR | TEACHING_ASSISTANT
    const department =
        data.coordinatorFields?.department ??
        data.teachingAssistantFields?.department ??
        undefined;

    const body: CreateGenericUserApiRequest = {
        firstName: data.firstName,
        lastName: data.lastName,
        email: data.email,
        role: data.role,
        department: department || undefined,
    };

    const res = await fetch(`${API_BASE_URL}/api/coordinator/users/create`, {
        method: 'POST',
        headers,
        body: JSON.stringify(body),
    });

    if (!res.ok) await handleApiError(res);
}


// ─── User Listing ─────────────────────────────────────────────────────────────

export interface UserListParams {
    page: number;
    size: number;
    search?: string;
    role?: string;
    status?: string;
}

export async function getUserList(params: UserListParams, token: string): Promise<UserListResponse> {
    const query = new URLSearchParams();
    query.set('page', String(params.page));
    query.set('size', String(params.size));
    if (params.search) query.set('search', params.search);
    if (params.role) query.set('role', params.role);
    if (params.status) query.set('status', params.status);

    const res = await fetch(`${API_BASE_URL}/api/coordinator/users?${query}`, {
        headers: { Authorization: `Bearer ${token}` },
    });

    if (!res.ok) throw new Error('serverError');
    return res.json();
}

export async function getUserStats(token: string): Promise<UserStats> {
    const res = await fetch(`${API_BASE_URL}/api/coordinator/users/stats`, {
        headers: { Authorization: `Bearer ${token}` },
    });

    if (!res.ok) throw new Error('serverError');
    return res.json();
}

// ─── Bulk Student Import ───────────────────────────────────────────────────────
//
// POST /api/coordinator/students/import  (multipart/form-data, field = "file")
//
// The backend returns:
//   { success, totalRows, insertedCount, updatedCount, failedCount, errors }
// We map insertedCount + updatedCount → importedCount for the frontend.
//

export async function importStudentsByExcel(
    file: File,
    token: string
): Promise<BulkUploadResult> {
    const formData = new FormData();
    formData.append('file', file);

    const res = await fetch(`${API_BASE_URL}/api/coordinator/students/import`, {
        method: 'POST',
        headers: {
            Authorization: `Bearer ${token}`,
        },
        body: formData,
    });

    if (res.status === 400) {
        const body = await res.json().catch(() => ({ errors: [] }));
        return {
            importedCount: 0,
            errors: (body.errors ?? []).map((e: { rowNumber?: number; row?: number; field: string; message: string }) => ({
                row: e.rowNumber ?? e.row ?? 0,
                field: e.field,
                message: e.message,
            })),
        };
    }

    if (!res.ok) {
        throw new Error('serverError');
    }

    const body = await res.json().catch(() => ({ insertedCount: 0, updatedCount: 0, errors: [] }));

    // Map backend field names → frontend BulkUploadResult shape
    const importedCount = (body.insertedCount ?? 0) + (body.updatedCount ?? 0);
    const errors = (body.errors ?? []).map((e: { rowNumber?: number; row?: number; field: string; message: string }) => ({
        row: e.rowNumber ?? e.row ?? 0,
        field: e.field,
        message: e.message,
    }));

    return { importedCount, errors };
}
