import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { LanguageSwitcher } from './LanguageSwitcher';
import { ThemeToggle } from './ThemeToggle';

export function PageHeader() {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();

  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        marginBottom: '32px',
      }}
    >
      <button
        onClick={() => navigate(-1)}
        className="bg-transparent border-none text-primary hover:text-primary-hover text-body-sm font-semibold cursor-pointer font-sans p-0 flex items-center gap-1 transition-colors duration-150"
      >
        ← {t('auth:backToLogin')}
      </button>

      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
        <LanguageSwitcher />
        <ThemeToggle />
      </div>
    </div>
  );
}
