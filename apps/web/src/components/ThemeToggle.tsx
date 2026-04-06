import { useTheme } from '../design-system';

export function ThemeToggle() {
  const { themeMode, toggleTheme } = useTheme();
  const isDark = themeMode === 'dark';

  return (
    <button
      onClick={toggleTheme}
      aria-label={`Switch to ${isDark ? 'light' : 'dark'} mode`}
      className="w-[52px] h-7 rounded-full border border-border bg-bg-subtle cursor-pointer p-[3px] flex items-center justify-start shadow-inner flex-shrink-0"
    >
      <span
        className={[
          'w-5 h-5 rounded-full bg-surface-raised shadow-sm flex items-center justify-center text-[11px] flex-shrink-0',
          'transition-transform duration-[550ms] ease-[cubic-bezier(0.4,0,0.2,1)]',
          isDark ? 'translate-x-6' : 'translate-x-0',
        ].join(' ')}
      >
        {isDark ? '🌙' : '☀️'}
      </span>
    </button>
  );
}
