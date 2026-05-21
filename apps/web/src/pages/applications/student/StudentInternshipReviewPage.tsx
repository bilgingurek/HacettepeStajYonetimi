import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Check, AlertTriangle } from 'lucide-react';
import {
  getInternshipDetails,
  submitInternshipDocuments,
  openInternshipDocument,
  type InternshipDetailsResponse,
} from '../../../services/internshipApplications';
import type { RuleEvaluationSummary } from '../../../features/applications/types';
import { FinalReviewCard } from '../../../features/applications/components/FinalReviewCard';
import { DocumentChecklist } from '../../../features/applications/components/DocumentChecklist';
import { RuleViolationPanel } from '../../../features/applications/components/RuleViolationPanel';
import { SubmissionReadinessPanel } from '../../../features/applications/components/SubmissionReadinessPanel';
import { Button } from '../../../components/Button';

export function StudentInternshipReviewPage() {
  const { t } = useTranslation('applications');
  const navigate = useNavigate();

  const [data, setData] = useState<InternshipDetailsResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [rulesSummary, setRulesSummary] = useState<RuleEvaluationSummary | null>(null);
  const [disclaimerAccepted, setDisclaimerAccepted] = useState(false);

  const isSubmitted = data ? (data.status !== 'DRAFT' && data.status !== 'RULE_CHECK_FAILED') : false;

  const internshipId = useMemo(() => {
    const raw = localStorage.getItem('internshipApplications.activeInternshipId');
    return raw ? Number(raw) : null;
  }, []);

  useEffect(() => {
    if (!internshipId) {
      setLoading(false);
      setError('internshipNotFound');
      setTimeout(() => navigate('/student/applications', { replace: true }), 1200);
      return;
    }
    setLoading(true);
    getInternshipDetails(internshipId)
      .then((res) => {
        setData(res);
        if (res.ruleEvaluationSummary) {
          setRulesSummary(res.ruleEvaluationSummary as RuleEvaluationSummary);
        }
      })
      .catch((e) => setError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }, [internshipId, navigate]);

  async function handleSubmit() {
    if (!internshipId) return;
    setSubmitting(true);
    setError(null);
    setRulesSummary(null);
    try {
      const res = await submitInternshipDocuments(internshipId, {
        disclaimerAccepted,
        reportIsEnglish: true,
      });
      setData(res);
      const summary = res.ruleEvaluationSummary;
      if (summary) setRulesSummary(summary as RuleEvaluationSummary);
    } catch (e: unknown) {
      setError(String((e as { message?: unknown })?.message ?? 'serverError'));
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return (
      <div className="mx-auto max-w-6xl">
        <div className="rounded-card bg-card p-card-padding shadow-card">
          <p className="text-body-sm text-text-muted">{t('review.loading')}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-6xl space-y-8 pb-16">
      {/* Stepper */}
      <section className="pt-2">
        <div className="mx-auto max-w-3xl">
          <div className="relative flex items-center justify-between">
            <div className="absolute left-0 top-1/2 h-px w-full -translate-y-1/2 bg-surface" />
            {[
              { n: 1, label: t('steps.selection'), done: true, active: false },
              { n: 2, label: t('reportUpload.stepLabel'), done: true, active: false },
              { n: 3, label: t('steps.review'), done: false, active: true },
            ].map((step) => (
              <div key={step.n} className="relative flex flex-col items-center gap-2">
                <div
                  className={[
                    'flex items-center justify-center rounded-badge shadow-card',
                    step.active
                      ? 'h-12 w-12 bg-primary text-white ring-4 ring-primary-muted'
                      : step.done
                      ? 'h-10 w-10 bg-primary text-white'
                      : 'h-10 w-10 bg-surface text-text-muted shadow-sm',
                  ].join(' ')}
                >
                  {step.done && !step.active ? <Check size={16} /> : step.n}
                </div>
                <span className={`text-micro ${step.active ? 'text-primary' : 'text-text-muted'}`}>
                  {step.label}
                </span>
              </div>
            ))}
          </div>
        </div>
      </section>

      <header className="space-y-1">
        <h1 className="text-h1 text-primary">{t('review.pageTitle')}</h1>
        <p className="text-body-sm text-text-secondary">{t('review.subtitle')}</p>
      </header>

      {/* Error banner */}
      {error && (
        <div className="rounded-card bg-danger-subtle p-card-padding flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">
            {t(`errors.${error}`, { defaultValue: error })}
          </p>
        </div>
      )}

      {data && (
        <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
          {/* Left: review content */}
          <div className="space-y-6 lg:col-span-2">
            <FinalReviewCard data={data} />
            <DocumentChecklist
              data={data}
              onView={(type) => internshipId && void openInternshipDocument(internshipId, type)}
            />

            {rulesSummary && <RuleViolationPanel summary={rulesSummary} />}

            <div className="flex items-center gap-3">
              {isSubmitted ? (
                <Button
                  type="button"
                  variant="primary"
                  onClick={() => navigate('/student/applications')}
                >
                  {t('review.backToDashboard')}
                </Button>
              ) : (
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => navigate('/student/applications/report-upload')}
                  disabled={submitting}
                >
                  {t('review.backToDocuments')}
                </Button>
              )}
            </div>
          </div>

          {/* Right: readiness + submit */}
          <div className="lg:col-span-1">
            <SubmissionReadinessPanel
              data={data}
              summary={rulesSummary}
              disclaimerAccepted={disclaimerAccepted}
              onDisclaimerChange={setDisclaimerAccepted}
              onSubmit={handleSubmit}
              submitting={submitting}
            />
          </div>
        </div>
      )}

      {!data && !loading && !error && (
        <div className="rounded-card bg-card p-card-padding shadow-card text-center">
          <p className="text-body-sm text-text-muted">{t('review.noData')}</p>
        </div>
      )}
    </div>
  );
}
