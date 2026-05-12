import { z } from 'zod';

// ─── Base fields (always required) ────────────────────────────────────────────

const baseSchema = z.object({
    firstName: z.string().min(1, 'validation.firstNameRequired'),
    lastName: z.string().min(1, 'validation.lastNameRequired'),
    email: z
        .string()
        .min(1, 'validation.emailRequired')
        .email('validation.emailInvalid'),
    role: z
        .string({ error: 'validation.roleRequired' })
        .refine(
            (v) => ['STUDENT', 'COORDINATOR', 'ADMIN', 'TEACHING_ASSISTANT', 'SUPERVISOR'].includes(v),
            { message: 'validation.roleRequired' }
        ),
    // Student fields
    studentNumber: z.string().optional(),
    department: z.string().optional(),
    classYear: z.string().optional(),
    programType: z.string().optional(),
    mandatoryInternshipEligibilityStatus: z.string().optional(),
});

// ─── Cross-field validation (role-aware) ──────────────────────────────────────

export const singleUserSchema = baseSchema.superRefine((data, ctx) => {
    if (data.role === 'STUDENT') {
        if (!data.studentNumber || data.studentNumber.trim() === '') {
            ctx.addIssue({
                code: z.ZodIssueCode.custom,
                message: 'validation.studentNumberRequired',
                path: ['studentNumber'],
            });
        }
        if (!data.department || data.department.trim() === '') {
            ctx.addIssue({
                code: z.ZodIssueCode.custom,
                message: 'validation.departmentRequired',
                path: ['department'],
            });
        }
        const year = Number(data.classYear);
        if (!data.classYear || data.classYear.trim() === '') {
            ctx.addIssue({
                code: z.ZodIssueCode.custom,
                message: 'validation.classYearRequired',
                path: ['classYear'],
            });
        } else if (isNaN(year) || year < 1 || year > 6) {
            ctx.addIssue({
                code: z.ZodIssueCode.custom,
                message: 'validation.classYearInvalid',
                path: ['classYear'],
            });
        }
        if (!data.programType || data.programType === '') {
            ctx.addIssue({
                code: z.ZodIssueCode.custom,
                message: 'validation.programTypeRequired',
                path: ['programType'],
            });
        }
        if (
            !data.mandatoryInternshipEligibilityStatus ||
            data.mandatoryInternshipEligibilityStatus === ''
        ) {
            ctx.addIssue({
                code: z.ZodIssueCode.custom,
                message: 'validation.eligibilityRequired',
                path: ['mandatoryInternshipEligibilityStatus'],
            });
        }
    }

    if (data.role === 'COORDINATOR' || data.role === 'TEACHING_ASSISTANT' || data.role === 'SUPERVISOR') {
        if (!data.department || data.department.trim() === '') {
            ctx.addIssue({
                code: z.ZodIssueCode.custom,
                message: 'validation.departmentRequired',
                path: ['department'],
            });
        }
    }
});

export type SingleUserSchemaType = z.infer<typeof singleUserSchema>;
