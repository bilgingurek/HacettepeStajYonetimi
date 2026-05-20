import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
  ArrowLeft,
  User,
  Briefcase,
  FileText,
  CheckCircle,
  Star,
  AlertTriangle,
  ClipboardCheck,
} from 'lucide-react';
import {
  getSupervisorApplicationDetail,
  submitSupervisorEvaluation,
  openSupervisorDocument,
  type SupervisorApplicationDetail,
} from '../../../../services/supervisorEvaluation';
import { Button } from '../../../../components/Button';

type RatingKey = 'technicalSkills' | 'communication' | 'punctuality' | 'overallPerformance';

const RATING_FIELDS: { key: RatingKey; labelKey: string }[] = [
  { key: 'technicalSkills', labelKey: 'supervisorEval.ratingTechnicalSkills' },
  { key: 'communication', labelKey: 'supervisorEval.ratingCommunication' },
  { key: 'punctuality', labelKey: 'supervisorEval.ratingPunctuality' },
  { key: 'overallPerformance', labelKey: 'supervisorEval.ratingOverallPerformance' },
];

const RATING_VALUES: ReadonlyArray<1 | 2 | 3 | 4 | 5> = [1, 2, 3, 4, 5];

function InfoField({ label, value }: { label: string; value: string | number | null | undefined }) {
  return (
    <div>
      <p className="text-caption text-text-muted">{label}</p>
      <p className="mt-0.5 text-body-sm font-semibold text-text-primary">{value ?? '—'}</p>
    </div>
  );
}

function SectionCard({
  icon: Icon,
  title,
  children,
}: {
  icon: typeof User;
  title: string;
  children: React.ReactNode;
}) {
  return (
    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
      <div className="mb-5 flex items-center gap-3">
        <div className="flex h-9 w-9 items-center justify-center rounded-control bg-primary-subtle text-primary">
          <Icon size={16} />
        </div>
        <h2 className="text-h3 text-text-primary">{title}</h2>
      </div>
      {children}
    </div>
  );
}

interface RatingSelectorProps {
  label: string;
  value: number | null;
  onChange: (n: number) => void;
}

function RatingSelector({ label, value, onChange }: RatingSelectorProps) {
  return (
    <div className="flex flex-col gap-2">
      <span className="text-body-sm font-semibold text-text-primary">{label}</span>
      <div className="flex items-center gap-2">
        {RATING_VALUES.map((n) => {
          const active = value !== null && n <= value;
          return (
            <button
              key={n}
              type="button"
              onClick={() => onChange(n)}
              aria-label={String(n)}
              className={[
                'flex h-9 w-9 items-center justify-center rounded-control border transition-colors',
                active
                  ? 'border-primary bg-primary-subtle text-primary'
                  : 'border-border bg-surface text-text-muted hover:bg-card-hover',
              ].join(' ')}
            >
              <Star size={16} className={active ? 'fill-current' : ''} />
            </button>
          );
        })}
        <span className="ml-2 text-body-sm text-text-muted">{value ?? '—'} / 5</span>
      </div>
    </div>
  );
}

export function SupervisorEvaluationDetailPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();
  const { id } = useParams<{ id: string }>();
  const internshipId = Number(id);

  const [detail, setDetail] = useState<SupervisorApplicationDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);

  const [technicalSkills, setTechnicalSkills] = useState<number | null>(null);
  const [communication, setCommunication] = useState<number | null>(null);
  const [punctuality, setPunctuality] = useState<number | null>(null);
  const [overallPerformance, setOverallPerformance] = useState<number | null>(null);
  const [comments, setComments] = useState('');

  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [submitSuccess, setSubmitSuccess] = useState(false);

  useEffect(() => {
    if (!internshipId) return;
    getSupervisorApplicationDetail(internshipId)
      .then(setDetail)
      .catch((e) => setLoadError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }, [internshipId]);

  const canEvaluate = detail?.status === 'WAITING_COMPANY_CONFIRMATION';
  const hasEvaluation = detail?.evaluationId !== null && detail?.evaluationId !== undefined;

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setSubmitError(null);

    if (
      technicalSkills === null ||
      communication === null ||
      punctuality === null ||
      overallPerformance === null
    ) {
      setSubmitError(t('supervisorEval.ratingsRequired'));
      return;
    }

    setSubmitting(true);
    try {
      const updated = await submitSupervisorEvaluation(internshipId, {
        technicalSkills,
        communication,
        punctuality,
        overallPerformance,
        comments: comments.trim(),
      });
      setDetail(updated);
      setSubmitSuccess(true);
    } catch (err: unknown) {
      setSubmitError(String((err as { message?: unknown })?.message ?? 'submitError'));
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return (
      <div className="rounded-card bg-card p-card-padding shadow-card">
        <p className="text-body-sm text-text-muted">{t('supervisorEval.loading')}</p>
      </div>
    );
  }

  if (loadError || !detail) {
    return (
      <div className="rounded-card border border-border bg-danger-subtle p-card-padding shadow-card flex items-start gap-3">
        <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
        <p className="text-body-sm text-text-primary">{t('supervisorEval.serverError')}</p>
      </div>
    );
  }

  const evaluationRatings = hasEvaluation
    ? [
        { labelKey: 'supervisorEval.ratingTechnicalSkills', value: detail.evaluationTechnicalSkills },
        { labelKey: 'supervisorEval.ratingCommunication', value: detail.evaluationCommunication },
        { labelKey: 'supervisorEval.ratingPunctuality', value: detail.evaluationPunctuality },
        { labelKey: 'supervisorEval.ratingOverallPerformance', value: detail.evaluationOverallPerformance },
      ]
    : [];

  return (
    <div className="flex flex-col gap-section-gap pb-16">
      {/* Back link */}
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={() => navigate('/supervisor/evaluations')}
          className="flex items-center gap-1.5 text-body-sm text-text-muted hover:text-text-primary transition-colors"
        >
          <ArrowLeft size={16} />
          {t('supervisorEval.backToList')}
        </button>
      </div>

      <div className="grid gap-content-gap lg:grid-cols-3">
        {/* Left column */}
        <div className="flex flex-col gap-content-gap lg:col-span-2">

          {/* Student Info */}
          <SectionCard icon={User} title={t('supervisorEval.studentInfo')}>
            <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-3">
              <InfoField label={t('supervisorEval.tableStudentName')} value={detail.studentName} />
              <InfoField label={t('supervisorEval.tableStudentNumber')} value={detail.studentNumber} />
              <InfoField label={t('supervisorEval.emailLabel')} value={detail.studentEmail} />
            </div>
          </SectionCard>

          {/* Application Info */}
          <SectionCard icon={Briefcase} title={t('supervisorEval.applicationInfo')}>
            <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-3">
              <InfoField label={t('supervisorEval.tableCourse')} value={detail.courseCode} />
              <InfoField label={t('supervisorEval.titleLabel')} value={detail.title} />
              <InfoField label={t('supervisorEval.startDateLabel')} value={detail.startDate} />
              <InfoField label={t('supervisorEval.endDateLabel')} value={detail.endDate} />
              <InfoField label={t('supervisorEval.workingDaysLabel')} value={detail.workingDays} />
              <InfoField label={t('supervisorEval.companyLabel')} value={detail.companyName} />
              <InfoField
                label={t('supervisorEval.tableSubmitted')}
                value={new Date(detail.submittedAt).toLocaleDateString()}
              />
            </div>
          </SectionCard>

          {/* Documents */}
          <SectionCard icon={FileText} title={t('supervisorEval.documents')}>
            {!detail.reportUploaded && !detail.resultUploaded ? (
              <p className="text-body-sm text-text-muted">{t('supervisorEval.noDocuments')}</p>
            ) : (
              <div className="space-y-3">
                {detail.reportUploaded && (
                  <div className="flex items-center justify-between rounded-control border border-border bg-surface px-4 py-3">
                    <div className="flex items-center gap-3">
                      <FileText size={16} className="text-primary" />
                      <div>
                        <p className="text-body-sm font-semibold text-text-primary">{t('supervisorEval.reportLabel')}</p>
                        {detail.reportFileName && (
                          <p className="text-caption text-text-muted">{detail.reportFileName}</p>
                        )}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => void openSupervisorDocument(internshipId, 'REPORT')}
                      className="text-body-sm font-semibold text-primary hover:underline"
                    >
                      {t('supervisorEval.viewDocument')}
                    </button>
                  </div>
                )}
                {detail.resultUploaded && (
                  <div className="flex items-center justify-between rounded-control border border-border bg-surface px-4 py-3">
                    <div className="flex items-center gap-3">
                      <FileText size={16} className="text-primary" />
                      <div>
                        <p className="text-body-sm font-semibold text-text-primary">{t('supervisorEval.resultLabel')}</p>
                        {detail.resultFileName && (
                          <p className="text-caption text-text-muted">{detail.resultFileName}</p>
                        )}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => void openSupervisorDocument(internshipId, 'RESULT')}
                      className="text-body-sm font-semibold text-primary hover:underline"
                    >
                      {t('supervisorEval.viewDocument')}
                    </button>
                  </div>
                )}
              </div>
            )}
          </SectionCard>

          {/* Existing evaluation (read-only) */}
          {hasEvaluation && (
            <SectionCard icon={ClipboardCheck} title={t('supervisorEval.existingEvaluation')}>
              <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-2">
                {evaluationRatings.map(({ labelKey, value }) => (
                  <div key={labelKey}>
                    <p className="text-caption text-text-muted">{t(labelKey)}</p>
                    <p className="mt-0.5 text-body-sm font-semibold text-text-primary">
                      {value ?? '—'} / 5
                    </p>
                  </div>
                ))}
              </div>
              <div className="mt-4 grid grid-cols-2 gap-x-6 gap-y-3">
                <InfoField
                  label={t('supervisorEval.signedByLabel')}
                  value={detail.evaluationSupervisorEmail}
                />
                <InfoField
                  label={t('supervisorEval.signedAtLabel')}
                  value={
                    detail.evaluationSignedAt
                      ? new Date(detail.evaluationSignedAt).toLocaleString()
                      : null
                  }
                />
              </div>
              {detail.evaluationComments && (
                <div className="mt-4 rounded-control bg-surface px-4 py-3">
                  <p className="text-caption text-text-muted">{t('supervisorEval.commentsLabel')}</p>
                  <p className="mt-1 text-body-sm text-text-secondary">{detail.evaluationComments}</p>
                </div>
              )}
            </SectionCard>
          )}
        </div>

        {/* Right column — evaluation form or read-only state */}
        <div className="lg:col-span-1">
          <div className="sticky top-6 rounded-card border border-border bg-card p-card-padding shadow-card">
            {submitSuccess ? (
              <div className="flex flex-col items-center gap-4 py-4 text-center">
                <CheckCircle size={36} className="text-success-fg" />
                <div>
                  <p className="text-h4 text-text-primary">{t('supervisorEval.submitSuccess')}</p>
                  <p className="mt-1 text-body-sm text-text-secondary">
                    {t(`supervisorEval.status.${detail.status}`, detail.status)}
                  </p>
                </div>
                <Button variant="secondary" onClick={() => navigate('/supervisor/evaluations')}>
                  {t('supervisorEval.backToList')}
                </Button>
              </div>
            ) : !canEvaluate ? (
              <div className="flex flex-col gap-3">
                <p className="text-h4 text-text-primary">{t('supervisorEval.alreadyEvaluated')}</p>
                <p className="text-body-sm text-text-secondary">
                  {t(`supervisorEval.status.${detail.status}`, detail.status)}
                </p>
                <Button variant="secondary" onClick={() => navigate('/supervisor/evaluations')}>
                  {t('supervisorEval.backToList')}
                </Button>
              </div>
            ) : (
              <form onSubmit={handleSubmit} className="flex flex-col gap-form-field-gap">
                <div>
                  <h2 className="text-h3 text-text-primary">{t('supervisorEval.evaluationFormTitle')}</h2>
                  <p className="mt-1 text-body-sm text-text-muted">
                    {t('supervisorEval.evaluationFormSubtitle')}
                  </p>
                </div>

                <div className="flex flex-col gap-5">
                  {RATING_FIELDS.map(({ key, labelKey }) => {
                    const value =
                      key === 'technicalSkills' ? technicalSkills
                      : key === 'communication' ? communication
                      : key === 'punctuality' ? punctuality
                      : overallPerformance;
                    const setter =
                      key === 'technicalSkills' ? setTechnicalSkills
                      : key === 'communication' ? setCommunication
                      : key === 'punctuality' ? setPunctuality
                      : setOverallPerformance;
                    return (
                      <RatingSelector
                        key={key}
                        label={t(labelKey)}
                        value={value}
                        onChange={setter}
                      />
                    );
                  })}
                </div>

                <div>
                  <label
                    htmlFor="supervisor-eval-comments"
                    className="block text-body-sm font-semibold text-text-primary mb-form-label-gap"
                  >
                    {t('supervisorEval.commentsLabel')}
                  </label>
                  <textarea
                    id="supervisor-eval-comments"
                    rows={4}
                    value={comments}
                    onChange={(e) => setComments(e.target.value)}
                    placeholder={t('supervisorEval.commentsPlaceholder')}
                    className="w-full rounded-control border border-border bg-surface px-control-padding-x py-control-padding-y text-body-sm text-text-primary placeholder:text-text-muted focus:outline-none focus:border-primary focus:shadow-focus transition-all resize-none"
                  />
                </div>

                {submitError && (
                  <div className="flex items-start gap-2 rounded-control bg-danger-subtle px-4 py-3">
                    <AlertTriangle size={15} className="shrink-0 text-danger mt-0.5" />
                    <p className="text-body-sm text-danger">{submitError}</p>
                  </div>
                )}

                <Button type="submit" loading={submitting} fullWidth>
                  {t('supervisorEval.signAndSubmit')}
                </Button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
