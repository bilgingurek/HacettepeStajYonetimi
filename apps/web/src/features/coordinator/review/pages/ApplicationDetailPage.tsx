import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ArrowLeft, User, Briefcase, FileText, CheckCircle, XCircle, RotateCcw, AlertTriangle } from 'lucide-react';
import {
  getApplicationDetail,
  submitReview,
  openReviewDocument,
  type ApplicationDetail,
  type ReviewDecision,
} from '../../../../services/coordinatorReview';
import { Button } from '../../../../components/Button';

const DECISIONS: { value: ReviewDecision; labelKey: string; icon: typeof CheckCircle; color: string }[] = [
  { value: 'APPROVED', labelKey: 'review.decisionApprove', icon: CheckCircle, color: 'text-success-fg' },
  { value: 'REJECTED', labelKey: 'review.decisionReject', icon: XCircle, color: 'text-danger' },
  { value: 'REVISION_REQUIRED', labelKey: 'review.decisionRevision', icon: RotateCcw, color: 'text-warning-fg' },
];

function InfoField({ label, value }: { label: string; value: string | number | null | undefined }) {
  return (
    <div>
      <p className="text-caption text-text-muted">{label}</p>
      <p className="mt-0.5 text-body-sm font-semibold text-text-primary">{value ?? '—'}</p>
    </div>
  );
}

function SectionCard({ icon: Icon, title, children }: {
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

export function ApplicationDetailPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();
  const { id } = useParams<{ id: string }>();
  const internshipId = Number(id);

  const [detail, setDetail] = useState<ApplicationDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [decision, setDecision] = useState<ReviewDecision | null>(null);
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [submitSuccess, setSubmitSuccess] = useState(false);

  useEffect(() => {
    if (!internshipId) return;
    getApplicationDetail(internshipId)
      .then(setDetail)
      .catch((e) => setError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }, [internshipId]);

  const messageRequired = decision === 'REJECTED' || decision === 'REVISION_REQUIRED';
  const canReview = detail?.status === 'UNDER_REVIEW';

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!decision) { setSubmitError(t('review.decisionRequired')); return; }
    if (messageRequired && !message.trim()) { setSubmitError(t('review.messageRequired')); return; }

    setSubmitting(true);
    setSubmitError(null);
    try {
      const updated = await submitReview(internshipId, decision, message.trim());
      setDetail(updated);
      setSubmitSuccess(true);
    } catch (e: unknown) {
      setSubmitError(String((e as { message?: unknown })?.message ?? 'submitError'));
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return (
      <div className="rounded-card bg-card p-card-padding shadow-card">
        <p className="text-body-sm text-text-muted">{t('review.loading')}</p>
      </div>
    );
  }

  if (error || !detail) {
    return (
      <div className="rounded-card border border-danger/30 bg-danger-subtle p-card-padding shadow-card flex items-start gap-3">
        <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
        <p className="text-body-sm text-text-primary">{t('review.serverError')}</p>
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-section-gap pb-16">
      {/* Header */}
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={() => navigate('/coordinator/applications')}
          className="flex items-center gap-1.5 text-body-sm text-text-muted hover:text-text-primary transition-colors"
        >
          <ArrowLeft size={16} />
          {t('review.backToList')}
        </button>
      </div>


      <div className="grid gap-content-gap lg:grid-cols-3">
        {/* Left column */}
        <div className="flex flex-col gap-content-gap lg:col-span-2">

          {/* Student Info */}
          <SectionCard icon={User} title={t('review.studentInfo')}>
            <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-3">
              <InfoField label={t('review.tableStudentName')} value={detail.studentName} />
              <InfoField label={t('review.tableStudentNumber')} value={detail.studentNumber} />
              <InfoField label={t('appDetail.emailLabel')} value={detail.studentEmail} />
            </div>
          </SectionCard>

          {/* Application Info */}
          <SectionCard icon={Briefcase} title={t('review.applicationInfo')}>
            <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-3">
              <InfoField label={t('review.tableCourse')} value={detail.courseCode} />
              <InfoField label={t('appDetail.titleLabel')} value={detail.title} />
              <InfoField label={t('appDetail.startDateLabel')} value={detail.startDate} />
              <InfoField label={t('appDetail.endDateLabel')} value={detail.endDate} />
              <InfoField label={t('appDetail.workingDaysLabel')} value={detail.workingDays} />
              <InfoField label="Supervisor Email" value={detail.supervisorEmail} />
              <InfoField label="Supervisor Name" value={detail.supervisorName} />
              <InfoField label="Company Name" value={detail.companyName} />
              <InfoField
                label={t('review.tableSubmitted')}
                value={new Date(detail.submittedAt).toLocaleDateString()}
              />
            </div>
          </SectionCard>

          {/* Documents */}
          <SectionCard icon={FileText} title={t('review.documents')}>
            {!detail.reportUploaded && !detail.resultUploaded ? (
              <p className="text-body-sm text-text-muted">{t('review.noDocuments')}</p>
            ) : (
              <div className="space-y-3">
                {detail.reportUploaded && (
                  <div className="flex items-center justify-between rounded-control border border-border bg-surface px-4 py-3">
                    <div className="flex items-center gap-3">
                      <FileText size={16} className="text-primary" />
                      <div>
                        <p className="text-body-sm font-semibold text-text-primary">{t('appDetail.reportLabel')}</p>
                        {detail.reportFileName && (
                          <p className="text-caption text-text-muted">{detail.reportFileName}</p>
                        )}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => void openReviewDocument(internshipId, 'REPORT')}
                      className="text-body-sm font-semibold text-primary hover:underline"
                    >
                      {t('review.viewDocument')}
                    </button>
                  </div>
                )}
                {detail.resultUploaded && (
                  <div className="flex items-center justify-between rounded-control border border-border bg-surface px-4 py-3">
                    <div className="flex items-center gap-3">
                      <FileText size={16} className="text-primary" />
                      <div>
                        <p className="text-body-sm font-semibold text-text-primary">{t('appDetail.resultLabel')}</p>
                        {detail.resultFileName && (
                          <p className="text-caption text-text-muted">{detail.resultFileName}</p>
                        )}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => void openReviewDocument(internshipId, 'RESULT')}
                      className="text-body-sm font-semibold text-primary hover:underline"
                    >
                      {t('review.viewDocument')}
                    </button>
                  </div>
                )}
              </div>
            )}
          </SectionCard>

          {/* Previous review */}
          {detail.reviewDecision && (
            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
              <h2 className="text-h3 text-text-primary mb-4">{t('review.previousReview')}</h2>
              <div className="grid grid-cols-2 gap-x-6 gap-y-3">
                <InfoField label={t('review.reviewedBy')} value={detail.reviewerEmail} />
                <InfoField
                  label={t('review.reviewedAt')}
                  value={detail.reviewedAt ? new Date(detail.reviewedAt).toLocaleString() : null}
                />
              </div>
              {detail.reviewMessage && (
                <div className="mt-4 rounded-control bg-surface px-4 py-3">
                  <p className="text-body-sm text-text-secondary">{detail.reviewMessage}</p>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Right column — Decision form */}
        <div className="lg:col-span-1">
          <div className="sticky top-6 rounded-card border border-border bg-card p-card-padding shadow-card">
            {submitSuccess ? (
              <div className="flex flex-col items-center gap-4 py-4 text-center">
                <CheckCircle size={36} className="text-success-fg" />
                <div>
                  <p className="text-h4 text-text-primary">{t('review.submitSuccess')}</p>
                  <p className="mt-1 text-body-sm text-text-secondary">
                    {t(`review.status.${detail.status}`, detail.status)}
                  </p>
                </div>
                <Button
                  variant="secondary"
                  onClick={() => navigate('/coordinator/applications')}
                >
                  {t('review.backToList')}
                </Button>
              </div>
            ) : !canReview ? (
              <div className="flex flex-col gap-3">
                <p className="text-h4 text-text-primary">{t('review.alreadyReviewed')}</p>
                <p className="text-body-sm text-text-secondary">
                  {t(`review.status.${detail.status}`, detail.status)}
                </p>
                <Button variant="secondary" onClick={() => navigate('/coordinator/applications')}>
                  {t('review.backToList')}
                </Button>
              </div>
            ) : (
              <form onSubmit={handleSubmit} className="flex flex-col gap-form-field-gap">
                <div>
                  <h2 className="text-h3 text-text-primary">{t('review.decisionLabel')}</h2>
                  <p className="mt-1 text-body-sm text-text-muted">
                    {t('review.detailSubtitle')}
                  </p>
                </div>

                <fieldset className="flex flex-col gap-2">
                  {DECISIONS.map(({ value, labelKey, icon: Icon, color }) => {
                    const selected = decision === value;
                    return (
                      <label
                        key={value}
                        className={[
                          'flex cursor-pointer items-center gap-3 rounded-control border px-4 py-3 transition-all',
                          selected
                            ? 'border-primary bg-primary-subtle'
                            : 'border-border bg-surface hover:bg-card-hover',
                        ].join(' ')}
                      >
                        <input
                          type="radio"
                          name="decision"
                          value={value}
                          checked={selected}
                          onChange={() => setDecision(value)}
                          className="sr-only"
                        />
                        <Icon size={16} className={selected ? color : 'text-text-muted'} />
                        <span
                          className={[
                            'text-body-sm font-semibold',
                            selected ? 'text-text-primary' : 'text-text-secondary',
                          ].join(' ')}
                        >
                          {t(labelKey)}
                        </span>
                        {selected && (
                          <span className="ml-auto h-2 w-2 rounded-badge bg-primary" />
                        )}
                      </label>
                    );
                  })}
                </fieldset>

                <div>
                  <label
                    htmlFor="review-message"
                    className="block text-body-sm font-semibold text-text-primary mb-form-label-gap"
                  >
                    {t('review.messageLabel')}
                    {messageRequired && <span className="ml-1 text-danger">*</span>}
                  </label>
                  <textarea
                    id="review-message"
                    rows={5}
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    placeholder={t('review.messagePlaceholder')}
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
                  {t('review.submit')}
                </Button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
