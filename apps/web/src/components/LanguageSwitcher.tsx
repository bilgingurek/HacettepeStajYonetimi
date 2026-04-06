import { useTranslation } from 'react-i18next';

const LANGUAGES = [
    { code: 'tr', label: 'TR' },
    { code: 'en', label: 'EN' },
] as const;

type LanguageCode = (typeof LANGUAGES)[number]['code'];

export function LanguageSwitcher() {
    const { i18n } = useTranslation();
    const current = i18n.language?.slice(0, 2) as LanguageCode;

    function handleChange(code: LanguageCode) {
        i18n.changeLanguage(code);
    }

    return (
        <div role="group" aria-label="Language switcher" className="flex gap-1">
            {LANGUAGES.map(({ code, label }) => {
                const isActive = current === code;
                return (
                    <button
                        key={code}
                        onClick={() => handleChange(code)}
                        aria-pressed={isActive}
                        title={`Switch to ${label}`}
                        className={[
                            'h-8 px-[10px] rounded-control border border-border text-caption font-semibold font-sans cursor-pointer shadow-xs transition-colors duration-150',
                            isActive
                                ? 'bg-primary text-primary-fg'
                                : 'bg-surface text-text-secondary hover:bg-card-hover',
                        ].join(' ')}
                    >
                        {label}
                    </button>
                );
            })}
        </div>
    );
}
