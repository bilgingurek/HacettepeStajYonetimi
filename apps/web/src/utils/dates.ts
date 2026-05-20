import { useTranslation } from 'react-i18next';

const DEFAULT_OPTIONS: Intl.DateTimeFormatOptions = {
  day: 'numeric',
  month: 'short',
  year: 'numeric',
};

export function formatDate(
  iso: string | null | undefined,
  locale: string = 'en-GB',
  options: Intl.DateTimeFormatOptions = DEFAULT_OPTIONS,
): string | null {
  if (!iso) return null;
  return new Date(iso).toLocaleDateString(locale, options);
}

export function useFormatDate(options?: Intl.DateTimeFormatOptions) {
  const { i18n } = useTranslation();
  return (iso: string | null | undefined): string => {
    return formatDate(iso, i18n.language, options) ?? '—';
  };
}

export function daysUntil(iso: string | null | undefined): number | null {
  if (!iso) return null;
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}
