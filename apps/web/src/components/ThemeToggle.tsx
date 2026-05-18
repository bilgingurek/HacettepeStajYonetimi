import { useTranslation } from 'react-i18next';
import { useTheme } from '../design-system';
import { Sun, Moon } from 'lucide-react';

export function ThemeToggle() {
  const { themeMode, toggleTheme } = useTheme();
  const { t } = useTranslation('common');
  const isDark = themeMode === 'dark';

  return (
    <button
      onClick={toggleTheme}
      aria-label={t(isDark ? 'lightMode' : 'darkMode')}
      title={t(isDark ? 'lightMode' : 'darkMode')}
      className="h-8 w-8 rounded-control border border-border bg-surface text-text-secondary hover:bg-card-hover hover:text-text-primary flex items-center justify-center cursor-pointer shadow-xs transition-colors duration-150 flex-shrink-0"
    >
      {isDark ? (
        <Sun size={16} className="transition-transform duration-300 hover:rotate-45" />
      ) : (
        <Moon size={16} className="transition-transform duration-300 hover:-rotate-12" />
      )}
    </button>
  );
}

