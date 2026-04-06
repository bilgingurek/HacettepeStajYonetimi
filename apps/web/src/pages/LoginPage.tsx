import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { LoginForm } from '../components/LoginForm';
import { AuthLayout } from '../components/layout/AuthLayout';

export function LoginPage() {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();

  return (
    <AuthLayout subtitle="Internship Workflow Management System" showControls showFooter>
      <div className="flex flex-col gap-[10px]">
        <Button variant="primary" fullWidth type="button" onClick={() => navigate('/akademisyen-giris')}>
          {t('auth:academicianLogin')}
        </Button>
        <Button variant="secondary" fullWidth type="button" onClick={() => navigate('/ta-giris')}>
          {t('auth:taLogin')}
        </Button>
      </div>

      <div className="flex items-center gap-3">
        <div className="flex-1 h-px bg-border" />
        <span className="text-caption text-text-muted font-medium tracking-widest uppercase">
          {t('auth:studentLogin')}
        </span>
        <div className="flex-1 h-px bg-border" />
      </div>

      <LoginForm />

      <button
        type="button"
        onClick={() => navigate('/set-password')}
        className="bg-transparent border-none text-text-muted text-body cursor-pointer font-sans text-center p-0"
      >
        {t('auth:noAccount')}
      </button>
    </AuthLayout>
  );
}
