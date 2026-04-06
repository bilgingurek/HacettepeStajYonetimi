import type { ReactNode } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { LanguageSwitcher } from '../LanguageSwitcher';
import { ThemeToggle } from '../ThemeToggle';

interface AuthLayoutProps {
  children: ReactNode;
  subtitle?: string;
  showControls?: boolean;
  showFooter?: boolean;
}

export function AuthLayout({
  children,
  subtitle,
  showControls = false,
  showFooter = false,
}: AuthLayoutProps) {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();

  return (
    <div className="min-h-screen bg-bg flex flex-col items-center justify-center font-sans px-4 py-6">
      {showControls && (
        <div className="fixed top-4 right-4 flex gap-2">
          <LanguageSwitcher />
          <ThemeToggle />
        </div>
      )}

      <div className="text-center mb-7">
        <div className="w-14 h-14 bg-primary rounded-2xl flex items-center justify-center mx-auto mb-3">
          <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5" />
          </svg>
        </div>
        <h1 className="text-h1 text-text-primary">IWMS</h1>
        {subtitle && <p className="text-body text-text-muted mt-1">{subtitle}</p>}
      </div>

      <div className="bg-card border border-border rounded-card shadow-card p-8 w-full max-w-[420px] flex flex-col gap-5">
        {children}
      </div>

      {showFooter && (
        <div className="mt-6 flex items-center justify-between w-full max-w-[420px]">
          <button
            type="button"
            onClick={() => navigate('/help')}
            className="bg-transparent border-none text-text-muted text-body-sm cursor-pointer p-0 underline font-sans"
          >
            {t('auth:needHelp')}
          </button>
          <div className="flex gap-4">
            {(['terms', 'privacy', 'contact'] as const).map((key) => (
              <button
                key={key}
                type="button"
                onClick={() => navigate(`/${key}`)}
                className="bg-transparent border-none text-text-muted cursor-pointer text-body-sm font-sans p-0"
              >
                {t(`auth:${key}`)}
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
