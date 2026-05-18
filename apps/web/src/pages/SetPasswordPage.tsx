import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { API_BASE_URL } from '../services/api';
import { setPassword as setPasswordApi } from '../services/auth';
import { Button } from '../components/Button';
import { InputField } from '../components/InputField';
import { AuthLayout } from '../components/layout/AuthLayout';

const schema = z
  .object({
    password: z.string().min(8, 'Password must be at least 8 characters'),
    passwordConfirm: z.string(),
  })
  .refine((d) => d.password === d.passwordConfirm, {
    message: 'Passwords do not match',
    path: ['passwordConfirm'],
  });

type FormData = z.infer<typeof schema>;

export function SetPasswordPage() {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token') ?? '';

  const [tokenValid, setTokenValid] = useState<boolean | null>(null);
  const [done, setDone] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({ resolver: zodResolver(schema) });

  async function onSubmit(data: FormData) {
    setServerError(null);
    try {
      await setPasswordApi(token, data.password, data.passwordConfirm);
      setDone(true);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'serverError';
      setServerError(t(`auth:${msg}`));
    }
  }

  useEffect(() => {
    if (!token) {
      // Defer to avoid calling setState synchronously inside the effect body.
      Promise.resolve().then(() => setTokenValid(false));
      return;
    }
    fetch(`${API_BASE_URL}/api/auth/verify?token=${encodeURIComponent(token)}`)
      .then((res) => setTokenValid(res.ok))
      .catch(() => setTokenValid(false));
  }, [token]);

  if (tokenValid === null) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-bg">
        <span className="inline-block w-8 h-8 border-[3px] border-border border-t-primary rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <AuthLayout showControls>
      {!tokenValid ? (
        <>
          <div className="flex flex-col items-center text-center gap-3">
            <div className="w-12 h-12 rounded-full bg-danger-subtle flex items-center justify-center">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className="text-danger-fg">
                <circle cx="12" cy="12" r="10" />
                <line x1="12" y1="8" x2="12" y2="12" />
                <line x1="12" y1="16" x2="12.01" y2="16" />
              </svg>
            </div>
            <div>
              <h2 className="text-h3 text-text-primary mb-1">{t('auth:invalidToken')}</h2>
              <p className="text-body text-text-muted">{t('auth:invalidTokenDesc')}</p>
            </div>
          </div>
          <Button variant="primary" fullWidth onClick={() => navigate('/login')}>
            {t('auth:requestNewLink')}
          </Button>
          <button
            type="button"
            onClick={() => navigate('/login')}
            className="bg-transparent border-none text-text-muted text-body cursor-pointer font-sans text-center p-0"
          >
            ← {t('auth:backToLogin')}
          </button>
        </>
      ) : done ? (
        <>
          <div className="flex flex-col items-center text-center gap-3">
            <div className="w-12 h-12 rounded-full bg-success-subtle flex items-center justify-center">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" className="text-success-fg">
                <polyline points="20 6 9 17 4 12" />
              </svg>
            </div>
            <div>
              <h2 className="text-h3 text-text-primary mb-1">{t('auth:passwordSet')}</h2>
              <p className="text-body text-text-muted">{t('auth:passwordSetDesc')}</p>
            </div>
          </div>
          <Button variant="primary" fullWidth onClick={() => navigate('/login')}>
            {t('auth:signIn')}
          </Button>
        </>
      ) : (
        <>
          <div>
            <h2 className="text-h3 text-text-primary mb-1">{t('auth:setPasswordTitle')}</h2>
            <p className="text-body text-text-muted leading-normal">{t('auth:setPasswordDesc')}</p>
          </div>

          <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-form-field-gap" noValidate>
            <InputField
              label={t('auth:newPassword')}
              type={showPassword ? 'text' : 'password'}
              placeholder="••••••••"
              error={errors.password?.message}
              autoComplete="new-password"
              rightAddon={
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  className="bg-transparent border-none cursor-pointer p-0 text-text-muted flex items-center"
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

            <InputField
              label={t('auth:confirmPassword')}
              type={showPassword ? 'text' : 'password'}
              placeholder="••••••••"
              error={errors.passwordConfirm?.message}
              autoComplete="new-password"
              {...register('passwordConfirm')}
            />

            {serverError && (
              <div className="bg-danger-subtle border border-danger-border rounded-control px-[14px] py-[10px] text-body text-danger-fg">
                {serverError}
              </div>
            )}

            <Button variant="primary" fullWidth type="submit" loading={isSubmitting}>
              {t('auth:setPassword')}
            </Button>
          </form>
        </>
      )}
    </AuthLayout>
  );
}
