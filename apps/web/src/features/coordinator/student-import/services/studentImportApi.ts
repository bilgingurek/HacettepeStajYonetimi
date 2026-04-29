import { API_BASE_URL } from '../../../../services/api';
import type { BulkUploadResult, CreateUserRequest } from '../types/studentImport';

// ─── Single Student Create ─────────────────────────────────────────────────────
//
// POST /api/coordinator/students/create
// Accepted by both COORDINATOR and ADMIN (Spring @PreAuthorize).
//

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

export interface CreateStudentApiResponse {
    userId: number;
    email: string;
    firstName: string;
    lastName: string;
    studentNumber: string;
    message: string;
}

export async function createUser(
    data: CreateUserRequest,
    token: string
): Promise<void> {
    if (data.role !== 'STUDENT') {
        // Only student creation is implemented on the backend.
        // Admin single-user creation for other roles is a future TODO.
        throw new Error('notImplemented');
    }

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
        headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(body),
    });

    if (!res.ok) {
        const err = await res.json().catch(() => ({ message: 'serverError' }));
        // 409 = duplicate email / student number
        if (res.status === 409) {
            throw new Error(err.message ?? 'duplicateError');
        }
        // 400 = validation error
        if (res.status === 400) {
            throw new Error(err.message ?? 'validationError');
        }
        throw new Error('serverError');
    }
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
