import { useTranslation } from 'react-i18next';

export function StudentInternshipReportUploadPage() {
  const { t } = useTranslation(['applications']);

  return (
    <div className="mx-auto max-w-6xl space-y-2">
      <h1 className="text-h1 text-text-primary">
        {t('applications:steps.documents')}
      </h1>
      <p className="text-body-sm text-text-secondary">
        {t('applications:placeholders.uploadDesc')}
      </p>
    </div>
  );
}

