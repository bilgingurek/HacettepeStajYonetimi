import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Button } from '../components/Button';
import { LoginForm } from '../components/LoginForm';
import { SupervisorLoginForm } from '../components/SupervisorLoginForm';
import { AuthLayout } from '../components/layout/AuthLayout';
import { useState } from 'react';

type LoginMode = 'INTERNAL' | 'SUPERVISOR';

export function LoginPage() {
  const { t } = useTranslation(['auth']);
  const [mode, setMode] = useState<LoginMode>('INTERNAL');
  const navigate = useNavigate();

  return (
    <AuthLayout subtitle={t('auth:appSubtitle')} showControls showFooter>
      {/* Üst Butonlar: Mod Seçimi */}
      <div className="flex flex-col gap-[10px]">
        <Button 
          variant={mode === 'INTERNAL' ? 'primary' : 'secondary'} 
          fullWidth 
          type="button" 
          onClick={() => setMode('INTERNAL')}
        >
          {t('auth:universityLogin')} {/* "Hacettepe University Login" */}
        </Button>
        
        <Button 
          variant={mode === 'SUPERVISOR' ? 'primary' : 'secondary'} 
          fullWidth 
          type="button" 
          onClick={() => setMode('SUPERVISOR')}
        >
          {t('auth:supervisorEntry')} {/* "Supervisor Entry" */}
        </Button>
      </div>

      <div className="flex items-center gap-3">
        <div className="flex-1 h-px bg-border" />
        <span className="text-caption text-text-muted font-medium tracking-widest uppercase">
          {mode === 'INTERNAL' ? t('auth:internalAccess') : t('auth:externalAccess')}        </span>
        <div className="flex-1 h-px bg-border" />
      </div>

      {/* Dinamik Form Alanı */}
      {mode === 'INTERNAL' ? (
        <>
          <LoginForm />
          <button
            type="button"
            className="bg-transparent border-none text-text-muted text-body cursor-pointer font-sans text-center p-0 mt-2"
            onClick={() => navigate('/register')}
          >
            {t('auth:noAccount')}
          </button>
        </>
      ) : (
        <SupervisorLoginForm />
      )}
      
    </AuthLayout>
  );
}
