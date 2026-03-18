import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../features/auth/AuthContext';
import { login as loginApi } from '../services/auth';
import { Button } from './Button';
import { InputField } from './InputField';
import type { RoleName } from '../types/auth';

const loginSchema = z.object({
  email: z.email({ message: 'Invalid email address' }),
  password: z.string().min(6, { message: 'Password must be at least 6 characters' }),
});

type LoginFormData = z.infer<typeof loginSchema>;

const ROLE_ROUTES: Partial<Record<RoleName, string>> = {
  STUDENT: '/student/dashboard',
  COORDINATOR: '/coordinator/dashboard',
  SUPERVISOR: '/supervisor/dashboard',
  ADMIN: '/admin/dashboard',
  TEACHING_ASSISTANT: '/ta/dashboard',
};

export function LoginForm() {
  const { t } = useTranslation(['auth']);
  const { login } = useAuth();
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormData>({ resolver: zodResolver(loginSchema) });

  async function onSubmit(data: LoginFormData) {
    setServerError(null);
    try {
      const res = await loginApi(data);
      login(res.token, {
        userId: res.userId,
        email: res.email,
        displayName: res.displayName,
        roles: res.roles as RoleName[],
      });
      const primaryRole = res.roles[0] as RoleName;
      navigate(ROLE_ROUTES[primaryRole] ?? '/login');
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'serverError';
      setServerError(t(`auth:${msg}`, { defaultValue: t('auth:serverError') }));
    }
  }

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}
      noValidate
    >
      <InputField
        label={t('auth:workEmail')}
        type="email"
        placeholder="name@hacettepe.edu.tr"
        error={errors.email?.message}
        autoComplete="email"
        {...register('email')}
      />

      <InputField
        label={t('auth:password')}
        type={showPassword ? 'text' : 'password'}
        placeholder="••••••••"
        error={errors.password?.message}
        autoComplete="current-password"
        labelRight={
          <button
            type="button"
            onClick={() => navigate('/forgot-password')}
            style={{
              background: 'none',
              border: 'none',
              color: 'var(--color-primary)',
              fontSize: '0.8125rem',
              fontWeight: 500,
              cursor: 'pointer',
              padding: 0,
              fontFamily: 'var(--font-sans)',
            }}
          >
            {t('auth:forgotPassword')}
          </button>
        }
        rightAddon={
          <button
            type="button"
            onClick={() => setShowPassword((v) => !v)}
            style={{
              background: 'none',
              border: 'none',
              cursor: 'pointer',
              padding: 0,
              color: 'var(--color-text-muted)',
              display: 'flex',
              alignItems: 'center',
            }}
            aria-label={showPassword ? 'Hide password' : 'Show password'}
          >
            {showPassword ? (
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24" />
                <line x1="1" y1="1" x2="23" y2="23" />
              </svg>
            ) : (
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
            )}
          </button>
        }
        {...register('password')}
      />

      {serverError && (
        <div
          style={{
            background: '#fef2f2',
            border: '1px solid #fca5a5',
            borderRadius: 'var(--radius-lg)',
            padding: '10px 14px',
            fontSize: '0.875rem',
            color: '#dc2626',
            fontFamily: 'var(--font-sans)',
          }}
        >
          {serverError}
        </div>
      )}

      <Button variant="dark" fullWidth type="submit" loading={isSubmitting}>
        {t('auth:signIn')}
      </Button>
    </form>
  );
}
