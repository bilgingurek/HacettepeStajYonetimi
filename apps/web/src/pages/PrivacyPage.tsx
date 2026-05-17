import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { PageHeader } from '../components/PageHeader';

const SECTION_KEYS = ['s1', 's2', 's3', 's4', 's5', 's6'] as const;

export function PrivacyPage(): React.JSX.Element {
  const { t } = useTranslation('auth');
  const navigate = useNavigate();

  return (
    <div style={{ minHeight: '100vh', background: 'var(--color-bg)', fontFamily: 'var(--font-sans)', padding: '48px 24px' }}>
      <div style={{ maxWidth: '720px', margin: '0 auto' }}>
        <PageHeader />

        <h1 style={{ fontSize: '1.75rem', fontWeight: 700, color: 'var(--color-text-primary)', marginBottom: '8px' }}>
          {t('privacy')}
        </h1>
        <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', marginBottom: '32px' }}>
          {t('lastUpdated')}
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '24px', color: 'var(--color-text-primary)', lineHeight: 1.7, fontSize: '0.9375rem' }}>
          {SECTION_KEYS.map((key) => (
            <section key={key}>
              <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>
                {t(`privacyContent.${key}.title`)}
              </h2>
              <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
                {t(`privacyContent.${key}.body`)}
              </p>
            </section>
          ))}
        </div>

        <div style={{ marginTop: '40px' }}>
          <Button variant="secondary" onClick={() => navigate(-1)}>
            ← {t('backToLogin')}
          </Button>
        </div>
      </div>
    </div>
  );
}
