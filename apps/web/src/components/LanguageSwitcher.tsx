import { useTranslation } from 'react-i18next';

// ─── Supported languages ──────────────────────────────────────────────────────

const LANGUAGES = [
    { code: 'tr', label: 'TR' },
    { code: 'en', label: 'EN' },
] as const;

type LanguageCode = (typeof LANGUAGES)[number]['code'];

// ─── LanguageSwitcher ─────────────────────────────────────────────────────────

export function LanguageSwitcher() {
    const { i18n } = useTranslation();
    const current = i18n.language?.slice(0, 2) as LanguageCode;

    function handleChange(code: LanguageCode) {
        i18n.changeLanguage(code);
        // LanguageDetector automatically persists to localStorage under 'i18nextLng'
    }

    return (
        <div
            role="group"
            aria-label="Language switcher"
            style={{ display: 'flex', gap: '4px' }}
        >
            {LANGUAGES.map(({ code, label }) => {
                const isActive = current === code;
                return (
                    <button
                        key={code}
                        onClick={() => handleChange(code)}
                        aria-pressed={isActive}
                        title={`Switch to ${label}`}
                        style={{
                            height: '32px',
                            padding: '0 10px',
                            borderRadius: 'var(--radius-lg)',
                            border: '1px solid var(--color-border)',
                            background: isActive
                                ? 'var(--color-primary)'
                                : 'var(--color-surface)',
                            color: isActive
                                ? 'var(--color-primary-foreground)'
                                : 'var(--color-text-secondary)',
                            fontSize: '0.75rem',
                            fontWeight: 600,
                            fontFamily: 'var(--font-sans)',
                            cursor: 'pointer',
                            boxShadow: 'var(--shadow-xs)',
                            transition: 'background 0.15s ease, color 0.15s ease',
                        }}
                    >
                        {label}
                    </button>
                );
            })}
        </div>
    );
}
