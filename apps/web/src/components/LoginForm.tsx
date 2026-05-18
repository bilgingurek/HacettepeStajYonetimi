import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../features/auth/useAuth';
import { login as loginApi, initiateLogin as initiateApi } from '../services/auth';
import { Button } from './Button';
import { InputField } from './InputField';
import type { RoleName } from '../types/auth';

const loginSchema = z.object({
  email: z.string().email({ message: 'Invalid email address' }),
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
  const { login, user } = useAuth();
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);
  const [pendingEmail, setPendingEmail] = useState<string | null>(null);
  const [isResending, setIsResending] = useState(false);
  const [resendStatus, setResendStatus] = useState<'success' | 'error' | null>(null);

  // pendingRoute drives the post-login navigation.
  // We store it in state (not a ref) so the effect below runs reactively
  // after both `user` AND `pendingRoute` are set — no ref-during-render issues.
  const [pendingRoute, setPendingRoute] = useState<string | null>(null);

  // Navigate only after the user state has been committed to React.
  // This eliminates the race condition where navigate() would fire before
  // the setUser() update was flushed.
  useEffect(() => {
    if (user && pendingRoute) {
      navigate(pendingRoute, { replace: true });
      // Defer the state reset so we don't call setState synchronously in the effect.
      Promise.resolve().then(() => setPendingRoute(null));
    }
  }, [user, pendingRoute, navigate]);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormData>({ resolver: zodResolver(loginSchema) });

  async function onSubmit(data: LoginFormData) {
    setServerError(null);
    try {
      const res = await loginApi(data);
      const primaryRole = res.roles[0] as RoleName;
      const targetPath = ROLE_ROUTES[primaryRole] ?? '/login';

      // Set the pending route first, then update auth state.
      // The useEffect above will trigger navigate() once both are set.
      setPendingRoute(targetPath);
      login(res.token, {
        userId: res.userId,
        email: res.email,
        displayName: res.displayName,
        roles: res.roles as RoleName[],
      });
    } catch (err: unknown) {
      setPendingRoute(null);
      if (err instanceof Error && err.message === 'accountPendingSetup') {
        try {
          await initiateApi(data.email);
        } catch {
          // best-effort — show check-email state regardless
        }
        setPendingEmail(data.email);
        return;
      }
      const msg = err instanceof Error ? err.message : 'serverError';
      setServerError(t(`auth:${msg}`, { defaultValue: t('auth:serverError') }));
    }
  }

  if (pendingEmail) {
    return (
      <div className="flex flex-col gap-form-field-gap">
        <div className="text-center">
          <div className="text-[2.5rem] mb-3">📧</div>
          <h2 className="text-h3 text-text-primary mb-2">{t('auth:checkYourEmail')}</h2>
          <p className="text-body text-text-muted leading-normal mb-1">
            {t('auth:activationEmailSent')}{' '}
            <strong className="text-text-primary">{pendingEmail}</strong>
          </p>
        </div>

        {resendStatus === 'success' && (
          <div className="bg-success-subtle border border-success-border rounded-control px-[14px] py-[10px] text-body text-success-fg font-sans text-center">
            {t('auth:activationEmailResent')}
          </div>
        )}

        {resendStatus === 'error' && (
          <div className="bg-danger-subtle border border-danger-border rounded-control px-[14px] py-[10px] text-body text-danger-fg font-sans text-center">
            {t('auth:activationEmailResendFailed')}
          </div>
        )}

        <Button
          variant="secondary"
          fullWidth
          type="button"
          loading={isResending}
          onClick={async () => {
            setIsResending(true);
            setResendStatus(null);
            try {
              await initiateApi(pendingEmail);
              setResendStatus('success');
            } catch (err) {
              setResendStatus('error');
            } finally {
              setIsResending(false);
            }
          }}
        >
          {t('auth:resendActivation')}
        </Button>

        <button
          type="button"
          onClick={() => {
            setPendingEmail(null);
            setResendStatus(null);
          }}
          className="bg-transparent border-none text-primary hover:text-primary-hover text-body cursor-pointer font-sans text-center p-0 font-medium transition-colors duration-150"
        >
          ← {t('auth:backToLogin')}
        </button>
      </div>
    );
  }

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      className="flex flex-col gap-form-field-gap"
      noValidate
    >
      <InputField
        label={t('auth:universityEmail')}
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
            className="bg-transparent border-none text-primary text-body-sm font-medium cursor-pointer p-0 font-sans"
          >
            {t('auth:forgotPassword')}
          </button>
        }
        rightAddon={
          <button
            type="button"
            onClick={() => setShowPassword((v) => !v)}
            className="bg-transparent border-none cursor-pointer p-0 text-text-muted flex items-center"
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
        <div className="bg-danger-subtle border border-danger-border rounded-control px-[14px] py-[10px] text-body text-danger-fg font-sans">
          {serverError}
        </div>
      )}

      <Button variant="primary" fullWidth type="submit" loading={isSubmitting}>
        {t('auth:signIn')}
      </Button>
    </form>
  );
}
