import { CheckCircle, XCircle, Clock } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { InternshipDetailsResponse } from '../../../services/internshipApplications';
import type { RuleEvaluationSummary } from '../types';
import { Button } from '../../../components/Button';

interface Props {
  data: InternshipDetailsResponse;
  summary: RuleEvaluationSummary | null;
  disclaimerAccepted: boolean;
  onDisclaimerChange: (v: boolean) => void;
  onSubmit: () => void;
  submitting: boolean;
}

export function SubmissionReadinessPanel({
  data,
  summary,
  disclaimerAccepted,
  onDisclaimerChange,
  onSubmit,
  submitting,
}: Props) {
  const { t } = useTranslation('applications');

  const isSubmitted = data.status !== 'DRAFT' && data.status !== 'RULE_CHECK_FAILED';

  const canSubmit =
    !isSubmitted &&
    data.reportUploaded &&
    data.resultUploaded &&
    !!data.title &&
    !!data.startDate &&
    !!data.endDate &&
    !!data.workingDays &&
    !data.deadlinePassed &&
    disclaimerAccepted &&
    (!summary || !summary.hasBlockingFailure);

  const items = [
    { key: 'infoFilled', ok: !!(data.title && data.startDate && data.endDate && data.workingDays) },
    { key: 'reportUploaded', ok: data.reportUploaded },
    { key: 'resultUploaded', ok: data.resultUploaded },
    { key: 'deadlineOk', ok: !data.deadlinePassed },
    { key: 'disclaimerAccepted', ok: isSubmitted ? true : disclaimerAccepted },
    ...(summary ? [{ key: 'rulesPassed', ok: !summary.hasBlockingFailure }] : []),
  ];

  return (
    <div className="rounded-card bg-card p-card-padding shadow-card border border-border sticky top-6">
      <h2 className="text-h3 text-text-primary mb-4">{t('review.readinessTitle')}</h2>

      <div className="space-y-2.5">
        {items.map((item) => (
          <div key={item.key} className="flex items-center gap-3">
            {item.ok ? (
              <CheckCircle size={16} className="shrink-0 text-success" />
            ) : (
              <XCircle size={16} className="shrink-0 text-danger" />
            )}
            <span className={`text-body-sm ${item.ok ? 'text-text-primary' : 'text-danger'}`}>
              {t(`review.readinessItems.${item.key}`)}
            </span>
          </div>
        ))}
      </div>

      <hr className="my-4 border-border" />

      {/* Disclaimer */}
      <label className="flex items-start gap-3 cursor-pointer">
        <input
          type="checkbox"
          checked={isSubmitted ? true : disclaimerAccepted}
          onChange={(e) => !isSubmitted && onDisclaimerChange(e.target.checked)}
          disabled={isSubmitted}
          className="mt-1 h-4 w-4 rounded-sm border-border text-primary"
          id="final-disclaimer"
        />
        <span className="text-body-sm text-text-secondary leading-relaxed">
          {t('review.disclaimer')}
        </span>
      </label>

      {!isSubmitted ? (
        <Button
          type="button"
          variant="primary"
          fullWidth
          onClick={onSubmit}
          loading={submitting}
          disabled={!canSubmit || submitting}
          className="mt-5"
        >
          {submitting ? (
            <span className="flex items-center gap-2">
              <Clock size={14} />
              {t('review.submitting')}
            </span>
          ) : (
            t('review.submitButton')
          )}
        </Button>
      ) : (
        <div className="mt-5 rounded-control bg-success-subtle px-4 py-3 text-center border border-success-border">
          <p className="text-body-sm font-semibold text-success-fg">
            {t('review.successTitle')}
          </p>
          <p className="text-caption text-text-muted mt-1">{t('review.successDesc')}</p>
        </div>
      )}
    </div>
  );
}
