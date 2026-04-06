import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { PageHeader } from '../components/PageHeader';

export function PrivacyPage() : React.JSX.Element {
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
          {t('auth:privacy')}
        </h1>
        <p style={{ fontSize: '0.875rem', color: 'var(--color-text-muted)', marginBottom: '32px' }}>
          Son güncelleme: Mart 2026
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '24px', color: 'var(--color-text-primary)', lineHeight: 1.7, fontSize: '0.9375rem' }}>
          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>1. Toplanan Veriler</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              IWMS kapsamında ad, soyad, öğrenci numarası, e-posta adresi, staj bilgileri ve yüklenen belgeler işlenmektedir. Bu veriler yalnızca staj sürecinin yürütülmesi için toplanmaktadır.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>2. Verilerin Kullanım Amacı</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Toplanan veriler; staj başvurularının değerlendirilmesi, belge takibi, onay süreçleri ve bölüm istatistiklerinin üretilmesi amacıyla kullanılmaktadır.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>3. Veri Güvenliği</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Verileriniz şifreli bağlantı (HTTPS) üzerinden iletilmekte ve güvenli sunucularda saklanmaktadır. Şifreler BCrypt ile hashlenip depolanmakta, düz metin olarak tutulmamaktadır.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>4. Üçüncü Taraflarla Paylaşım</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Verileriniz, staj yapılan şirket onay süreçleri dışında herhangi bir üçüncü tarafla paylaşılmamaktadır. Şirket yetkilileri yalnızca kendi stajyerlerine ait bilgilere erişebilir.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>5. Saklama Süresi</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              Staj verileri mezuniyet sonrasında en az 5 yıl boyunca arşivlenmektedir. Bu zorunluluk Yükseköğretim Kurulu düzenlemelerinden kaynaklanmaktadır.
            </p>
          </section>

          <section>
            <h2 style={{ fontSize: '1.125rem', fontWeight: 600, marginBottom: '8px' }}>6. Haklarınız</h2>
            <p style={{ margin: 0, color: 'var(--color-text-secondary)' }}>
              KVKK kapsamında verilerinize erişim, düzeltme ve silme talep edebilirsiniz. Talepleriniz için bölüm koordinatörlüğü ile iletişime geçin.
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
