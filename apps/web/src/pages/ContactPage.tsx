import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { PageHeader } from '../components/PageHeader';

export function ContactPage() {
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
          {t('auth:contact')}
        </h1>
        <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', marginBottom: '32px' }}>
          Hacettepe Üniversitesi — Bilgisayar Mühendisliği Bölümü
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          {[
            {
              icon: '🏛️',
              label: 'Adres',
              value: 'Hacettepe Üniversitesi Beytepe Kampüsü\nBilgisayar Mühendisliği Bölümü\n06800 Çankaya / Ankara',
            },
            {
              icon: '📧',
              label: 'Staj Koordinatörlüğü',
              value: 'staj@cs.hacettepe.edu.tr',
              href: 'mailto:staj@cs.hacettepe.edu.tr',
            },
            {
              icon: '🌐',
              label: 'Bölüm Web Sitesi',
              value: 'cs.hacettepe.edu.tr',
              href: 'https://cs.hacettepe.edu.tr',
            },
            {
              icon: '📞',
              label: 'Telefon',
              value: '+90 (312) 297 7500',
              href: 'tel:+903122977500',
            },
          ].map(({ icon, label, value, href }) => (
            <div
              key={label}
              style={{
                background: 'var(--color-card)',
                border: '1px solid var(--color-border)',
                borderRadius: 'var(--radius-xl)',
                padding: '20px 24px',
                display: 'flex',
                gap: '16px',
                alignItems: 'flex-start',
              }}
            >
              <span style={{ fontSize: '1.5rem', flexShrink: 0, marginTop: '2px' }}>{icon}</span>
              <div>
                <p style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--color-text-muted)', margin: '0 0 4px', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                  {label}
                </p>
                {href ? (
                  <a
                    href={href}
                    style={{ fontSize: '0.9375rem', color: 'var(--color-primary)', textDecoration: 'none', fontWeight: 500 }}
                  >
                    {value}
                  </a>
                ) : (
                  <p style={{ fontSize: '0.9375rem', color: 'var(--color-text-primary)', margin: 0, whiteSpace: 'pre-line' }}>
                    {value}
                  </p>
                )}
              </div>
            </div>
          ))}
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
