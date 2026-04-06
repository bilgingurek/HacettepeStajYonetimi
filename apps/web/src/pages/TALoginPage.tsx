import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { LoginForm } from '../components/LoginForm';
import { AuthLayout } from '../components/layout/AuthLayout';

export function TALoginPage() {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();

  return (
    <AuthLayout subtitle={t('auth:taLogin')} showControls>
      <LoginForm />
      <button
        type="button"
        onClick={() => navigate('/login')}
        className="bg-transparent border-none text-text-muted text-body cursor-pointer font-sans p-0 text-center"
      >
        ← {t('auth:backToLogin')}
      </button>
    </AuthLayout>
  );
}
