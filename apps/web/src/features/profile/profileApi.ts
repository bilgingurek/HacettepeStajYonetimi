import { API_BASE_URL } from '../../services/api';

// ── Types ──────────────────────────────────────────────────────────────────────

export interface StudentProfileData {
    studentNumber: string;
    department: string;
    classYear: number;
    programType: string | null;
    mandatoryInternshipEligibilityStatus: string;
}

export interface DepartmentProfileData {
    department: string | null;
    profileStatus: string;
}

export interface ProfileResponse {
    userId: number;
    email: string;
    firstName: string;
    lastName: string;
    displayName: string;
    accountStatus: string;
    roles: string[];
    studentProfile: StudentProfileData | null;
    coordinatorProfile: DepartmentProfileData | null;
    supervisorProfile: DepartmentProfileData | null;
    teachingAssistantProfile: DepartmentProfileData | null;
}

export interface UpdateProfileRequest {
    firstName: string;
    lastName: string;
}

// ── API calls ──────────────────────────────────────────────────────────────────

export async function getMyProfile(token: string): Promise<ProfileResponse> {
    const res = await fetch(`${API_BASE_URL}/api/profile/me`, {
        headers: { Authorization: `Bearer ${token}` },
    });
    if (!res.ok) throw new Error('serverError');
    return res.json();
}

export async function updateMyProfile(
    token: string,
    data: UpdateProfileRequest
): Promise<ProfileResponse> {
    const res = await fetch(`${API_BASE_URL}/api/profile/me`, {
        method: 'PATCH',
        headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(data),
    });
    if (res.status === 400) {
        const err = await res.json().catch(() => ({ message: 'validationError' }));
        throw new Error(err.message ?? 'validationError');
    }
    if (!res.ok) throw new Error('serverError');
    return res.json();
}
