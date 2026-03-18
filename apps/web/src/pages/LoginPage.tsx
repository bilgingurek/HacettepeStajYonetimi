import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { LoginForm } from '../components/LoginForm';
import { LanguageSwitcher } from '../components/LanguageSwitcher';
import { ThemeToggle } from '../components/ThemeToggle';

export function LoginPage() {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();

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

      {/* Logo + Title */}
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
        {/* Staff login buttons */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <Button variant="primary" fullWidth type="button" onClick={() => navigate('/akademisyen-giris')}>
            {t('auth:academicianLogin')}
          </Button>
          <Button variant="secondary" fullWidth type="button" onClick={() => navigate('/ta-giris')}>
            {t('auth:taLogin')}
          </Button>
        </div>

        {/* Divider */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          <div style={{ flex: 1, height: '1px', background: 'var(--color-border)' }} />
          <span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', fontWeight: 500, letterSpacing: '0.05em' }}>
            {t('auth:studentLogin')}
          </span>
          <div style={{ flex: 1, height: '1px', background: 'var(--color-border)' }} />
        </div>

        {/* Student login form */}
        <LoginForm />
      </div>

      {/* Footer */}
      <div
        style={{
          marginTop: '24px',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          width: '100%',
          maxWidth: '420px',
          fontSize: '0.8125rem',
          color: 'var(--color-text-muted)',
        }}
      >
        <button
          type="button"
          onClick={() => navigate('/help')}
          style={{
            background: 'none',
            border: 'none',
            color: 'var(--color-text-muted)',
            fontSize: '0.8125rem',
            cursor: 'pointer',
            fontFamily: 'var(--font-sans)',
            padding: 0,
            textDecoration: 'underline',
          }}
        >
          {t('auth:needHelp')}
        </button>
        <div style={{ display: 'flex', gap: '16px' }}>
          {(['terms', 'privacy', 'contact'] as const).map((key) => (
            <button
              key={key}
              type="button"
              onClick={() => navigate(`/${key}`)}
              style={{
                background: 'none',
                border: 'none',
                color: 'var(--color-text-muted)',
                cursor: 'pointer',
                fontSize: '0.8125rem',
                fontFamily: 'var(--font-sans)',
                padding: 0,
              }}
            >
              {t(`auth:${key}`)}
            </button>
          ))}
        </div>
      </div>

      <style>{`@keyframes spin { to { transform: rotate(360deg); } }`}</style>
    </div>
  );
}
