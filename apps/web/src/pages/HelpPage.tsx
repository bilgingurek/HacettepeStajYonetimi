import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { PageHeader } from '../components/PageHeader';

export function HelpPage() {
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
          Aşağıdaki sık karşılaşılan sorunlara göz atın.
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          {[
            {
              q: 'Şifremi unuttum, ne yapmalıyım?',
              a: 'Giriş sayfasındaki "Şifremi unuttum?" bağlantısına tıklayın. Kurumsal e-posta adresinizi girin; size şifre sıfırlama bağlantısı gönderilecektir.',
              action: { label: 'Şifremi Sıfırla', to: '/forgot-password' },
            },
            {
              q: 'Hesabıma erişemiyorum / hesabım kilitli.',
              a: 'Hesabınız askıya alınmış olabilir. Bölüm koordinatörüyle iletişime geçin.',
              action: { label: 'İletişim', to: '/contact' },
            },
            {
              q: 'Sisteme ilk kez giriş yapıyorum.',
              a: 'Koordinatörünüz hesabınızı oluşturduktan sonra size e-posta ile aktivasyon bağlantısı gönderir. Bu bağlantıyla şifrenizi belirleyip giriş yapabilirsiniz.',
            },
            {
              q: 'E-posta adresimi bilmiyorum.',
              a: 'Kurumsal e-posta adresiniz genellikle "isim.soyisim@hacettepe.edu.tr" formatındadır. Bilmiyorsanız koordinatörünüze danışın.',
            },
            {
              q: 'Sayfalar yüklenmiyor / hata alıyorum.',
              a: 'Tarayıcı önbelleğini temizleyip sayfayı yenilemeyi deneyin. Sorun devam ederse destek için iletişime geçin.',
              action: { label: 'İletişim', to: '/contact' },
            },
          ].map(({ q, a, action }) => (
            <div
              key={q}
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
                {q}
              </p>
              <p style={{ fontSize: '0.875rem', color: 'var(--color-text-secondary)', margin: 0, lineHeight: 1.6 }}>
                {a}
              </p>
              {action && (
                <button
                  type="button"
                  onClick={() => navigate(action.to)}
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
                  {action.label} →
                </button>
              )}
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
