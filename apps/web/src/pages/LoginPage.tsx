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
        <button 
          type="button" 
          onClick={() => setMode('INTERNAL')}
          className={[
            'h-11 px-5 rounded-control text-sm font-semibold font-sans cursor-pointer flex items-center justify-center gap-2 transition-all duration-150 w-full',
            mode === 'INTERNAL' 
              ? 'bg-[var(--color-primary-subtle)] text-primary border border-[var(--color-primary)] shadow-sm'
              : 'bg-surface text-text-secondary border border-border shadow-xs hover:bg-card-hover'
          ].join(' ')}
        >
          {t('auth:universityLogin')}
        </button>
        
        <button 
          type="button" 
          onClick={() => setMode('SUPERVISOR')}
          className={[
            'h-11 px-5 rounded-control text-sm font-semibold font-sans cursor-pointer flex items-center justify-center gap-2 transition-all duration-150 w-full',
            mode === 'SUPERVISOR' 
              ? 'bg-[var(--color-primary-subtle)] text-primary border border-[var(--color-primary)] shadow-sm'
              : 'bg-surface text-text-secondary border border-border shadow-xs hover:bg-card-hover'
          ].join(' ')}
        >
          {t('auth:supervisorEntry')}
        </button>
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
