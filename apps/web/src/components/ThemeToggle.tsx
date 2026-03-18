import { useTheme } from '../design-system';

export function ThemeToggle() {
  const { themeMode, toggleTheme } = useTheme();
  const isDark = themeMode === 'dark';

  return (
    <button
      onClick={toggleTheme}
      aria-label={`Switch to ${isDark ? 'light' : 'dark'} mode`}
      style={{
        width: '52px',
        height: '28px',
        borderRadius: '999px',
        border: '1px solid var(--color-border)',
        background: isDark ? '#1e1e2e' : '#e9eaf0',
        cursor: 'pointer',
        padding: '3px',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'flex-start',
        transition: 'background 0.55s ease, border-color 0.55s ease',
        flexShrink: 0,
        boxShadow: 'inset 0 1px 3px rgba(0,0,0,0.12)',
      }}
    >
      <span
        style={{
          width: '20px',
          height: '20px',
          borderRadius: '50%',
          background: isDark ? '#2d2d44' : '#ffffff',
          boxShadow: '0 1px 4px rgba(0,0,0,0.2)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontSize: '11px',
          flexShrink: 0,
          transform: isDark ? 'translateX(24px)' : 'translateX(0px)',
          transition: 'transform 0.55s cubic-bezier(0.4, 0, 0.2, 1), background 0.55s ease',
        }}
      >
        {isDark ? '🌙' : '☀️'}
      </span>
    </button>
  );
}
