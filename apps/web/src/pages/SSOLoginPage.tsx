import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { API_BASE_URL } from '../services/api';
import { Button } from '../components/Button';
import { InputField } from '../components/InputField';
import { ThemeToggle } from '../components/ThemeToggle';
import { LanguageSwitcher } from '../components/LanguageSwitcher';

const schema = z.object({
  email: z.email({ message: 'Invalid email address' }),
});

type FormData = z.infer<typeof schema>;

export function SSOLoginPage() {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();
  const [sent, setSent] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    getValues,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({ resolver: zodResolver(schema) });

  async function onSubmit(data: FormData) {
    setServerError(null);
    try {
      const res = await fetch(`${API_BASE_URL}/api/auth/initiate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: data.email }),
      });
      if (!res.ok) throw new Error();
      setSent(true);
    } catch {
      setServerError(t('auth:serverError'));
    }
  }

  return (
    <div
      style={{
        minHeight: '100vh',
        background: 'var(--color-bg)',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        fontFamily: 'var(--font-sans)',
        padding: '24px 16px',
      }}
    >
      {/* Top-right controls */}
      <div style={{ position: 'fixed', top: '16px', right: '16px', display: 'flex', gap: '8px' }}>
        <LanguageSwitcher />
        <ThemeToggle />
      </div>

      {/* Logo */}
      <div style={{ textAlign: 'center', marginBottom: '28px' }}>
        <div
          style={{
            width: '56px',
            height: '56px',
            background: 'var(--color-primary)',
            borderRadius: '16px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            margin: '0 auto 12px',
          }}
        >
          <svg width="28" height="28" viewBox="0 0 24 24" fill="white">
            <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5" stroke="white" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" fill="none" />
          </svg>
        </div>
        <h1 style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--color-text-primary)', margin: '0 0 4px' }}>
          IWMS
        </h1>
        <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', margin: 0 }}>
          Internship Workflow Management System
        </p>
      </div>

      {/* Card */}
      <div
        style={{
          background: 'var(--color-card)',
          border: '1px solid var(--color-border)',
          borderRadius: 'var(--radius-xl)',
          boxShadow: 'var(--shadow-card)',
          padding: '32px',
          width: '100%',
          maxWidth: '420px',
          display: 'flex',
          flexDirection: 'column',
          gap: '20px',
        }}
      >
        {sent ? (
          <>
            <div style={{ textAlign: 'center' }}>
              <div style={{ fontSize: '2.5rem', marginBottom: '12px' }}>📧</div>
              <h2 style={{ fontSize: '1.125rem', fontWeight: 600, color: 'var(--color-text-primary)', margin: '0 0 8px' }}>
                {t('auth:checkYourEmail')}
              </h2>
              <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', margin: 0, lineHeight: 1.6 }}>
                {t('auth:ssoLinkSent')}{' '}
                <strong style={{ color: 'var(--color-text-primary)' }}>{getValues('email')}</strong>
              </p>
            </div>
            <Button variant="secondary" fullWidth onClick={() => navigate('/login')}>
              ← {t('auth:backToLogin')}
            </Button>
          </>
        ) : (
          <>
            <div>
              <h2 style={{ fontSize: '1.125rem', fontWeight: 600, color: 'var(--color-text-primary)', margin: '0 0 4px' }}>
                {t('auth:ssoTitle')}
              </h2>
              <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', margin: 0, lineHeight: 1.5 }}>
                {t('auth:ssoDesc')}
              </p>
            </div>

            {/* Role badges */}
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
              {(['auth:roleCoordinator', 'auth:roleTA', 'auth:roleAdmin', 'auth:roleSupervisor'] as const).map((key) => (
                <span
                  key={key}
                  style={{
                    fontSize: '0.75rem',
                    fontWeight: 500,
                    padding: '3px 10px',
                    borderRadius: '999px',
                    background: 'var(--color-surface)',
                    border: '1px solid var(--color-border)',
                    color: 'var(--color-text-secondary)',
                  }}
                >
                  {t(key)}
                </span>
              ))}
            </div>

            <form onSubmit={handleSubmit(onSubmit)} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }} noValidate>
              <InputField
                label={t('auth:workEmail')}
                type="email"
                placeholder="name@hacettepe.edu.tr"
                error={errors.email?.message}
                autoComplete="email"
                {...register('email')}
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
                  }}
                >
                  {serverError}
                </div>
              )}

              <Button variant="primary" fullWidth type="submit" loading={isSubmitting}>
                {t('auth:sendLoginLink')}
              </Button>
            </form>

            <button
              type="button"
              onClick={() => navigate('/login')}
              style={{
                background: 'none',
                border: 'none',
                color: 'var(--color-text-muted)',
                fontSize: '0.875rem',
                cursor: 'pointer',
                fontFamily: 'var(--font-sans)',
                textAlign: 'center',
                padding: 0,
              }}
            >
              ← {t('auth:backToLogin')}
            </button>
          </>
        )}
      </div>
    </div>
  );
}
