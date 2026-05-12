import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { PageHeader } from '../components/PageHeader';

const FAQ_KEYS: Array<{ key: string; to?: string }> = [
  { key: 'forgotPassword', to: '/forgot-password' },
  { key: 'accountLocked', to: '/contact' },
  { key: 'firstTimeLogin' },
  { key: 'emailUnknown' },
  { key: 'pagesNotLoading', to: '/contact' },
];

export function HelpPage(){
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();

  return (
    <div
      style={{
        minHeight: '100vh',
        background: 'var(--color-bg)',
        fontFamily: 'var(--font-sans)',
        padding: '48px 24px',
      }}
    >
      <div style={{ maxWidth: '720px', margin: '0 auto' }}>
        <PageHeader />

        <h1 style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--color-text-primary)', marginBottom: '8px' }}>
          {t('auth:needHelp')}
        </h1>
        <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', marginBottom: '32px' }}>
          {t('auth:help.subtitle')}
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          {FAQ_KEYS.map(({ key, to }) => {
            const actionLabel = t(`auth:help.faqs.${key}.actionLabel`, { defaultValue: '' });
            const resolvedActionLabel = to
              ? actionLabel || t('auth:help.contactLabel')
              : '';
            return (
              <div
                key={key}
                style={{
                  background: 'var(--color-card)',
                  border: '1px solid var(--color-border)',
                  borderRadius: 'var(--radius-xl)',
                  padding: '20px 24px',
                  display: 'flex',
                  flexDirection: 'column',
                  gap: '8px',
                }}
              >
                <p style={{ fontSize: '0.9375rem', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>
                  {t(`auth:help.faqs.${key}.q`)}
                </p>
                <p style={{ fontSize: '0.875rem', color: 'var(--color-text-secondary)', margin: 0, lineHeight: 1.6 }}>
                  {t(`auth:help.faqs.${key}.a`)}
                </p>
                {to && (
                  <button
                    type="button"
                    onClick={() => navigate(to)}
                    style={{
                      alignSelf: 'flex-start',
                      background: 'none',
                      border: 'none',
                      color: 'var(--color-primary)',
                      fontSize: '0.875rem',
                      fontWeight: 500,
                      cursor: 'pointer',
                      fontFamily: 'var(--font-sans)',
                      padding: 0,
                    }}
                  >
                    {resolvedActionLabel} →
                  </button>
                )}
              </div>
            );
          })}
        </div>

        <div style={{ marginTop: '40px' }}>
          <Button variant="secondary" onClick={() => navigate(-1)}>
            ← {t('auth:backToLogin')}
          </Button>
        </div>
      </div>
    </div>
  );
}
