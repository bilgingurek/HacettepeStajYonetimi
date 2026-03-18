import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { PageHeader } from '../components/PageHeader';

export function TermsPage() {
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
          {t('auth:terms')}
        </h1>
        <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', marginBottom: '32px' }}>
          Son güncelleme: Mart 2026
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '24px', color: 'var(--color-text-primary)', lineHeight: 1.7, fontSize: '0.9375rem' }}>
          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>1. Genel Kullanım</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              IWMS (Internship Workflow Management System), Hacettepe Üniversitesi Bilgisayar Mühendisliği Bölümü'ne ait dahili bir staj yönetim platformudur. Sistemi yalnızca yetkili öğrenciler, koordinatörler, danışmanlar ve yöneticiler kullanabilir.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>2. Hesap Güvenliği</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Kullanıcılar, hesap bilgilerinin gizliliğinden sorumludur. Şifrenizi kimseyle paylaşmamalı ve şüpheli bir durumda koordinatörünüzle iletişime geçmelisiniz.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>3. Veri Kullanımı</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Sisteme yüklenen belgeler ve girilen bilgiler yalnızca staj süreçlerinin yönetimi amacıyla kullanılır. Veriler üçüncü taraflarla paylaşılmaz.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>4. Kabul Edilemez Kullanım</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Sistemi yanıltıcı bilgi girmek, başkasının hesabına erişmeye çalışmak veya sistemi bozmaya yönelik eylemler için kullanamazsınız. Bu tür ihlaller disiplin sürecine yol açabilir.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>5. Değişiklikler</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Bu koşullar bölüm koordinatörlüğü tarafından güncellenebilir. Önemli değişikliklerde kullanıcılar sistem üzerinden bilgilendirilir.
            </p>
          </section>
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
