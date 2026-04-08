import { useTranslation } from 'react-i18next';

export function StudentInternshipReviewPage() {
  const { t } = useTranslation(['applications']);

  return (
    <div className="mx-auto max-w-6xl space-y-2">
      <h1 className="text-h1 text-text-primary">
        {t('applications:steps.review')}
      </h1>
      <p className="text-body-sm text-text-secondary">
        {t('applications:placeholders.reviewDesc')}
      </p>
    </div>
  );
}

