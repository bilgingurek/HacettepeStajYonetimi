import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
  ArrowLeft,
  Briefcase,
  Building2,
  FileText,
  ClipboardCheck,
  AlertTriangle,
  CheckCircle,
  XCircle,
  RotateCcw,
} from 'lucide-react';
import {
  getInternshipHistoryDetail,
  openHistoryDocument,
  type InternshipHistoryDetail,
  type InternshipStatus,
  type ReviewDecision,
} from '../../../../services/studentHistory';

const STATUS_STYLES: Record<InternshipStatus, string> = {
  UNDER_REVIEW: 'bg-primary-subtle text-primary',
  APPROVED: 'bg-success-subtle text-success-fg',
  REJECTED: 'bg-danger-subtle text-danger',
  REVISION_REQUIRED: 'bg-warning-subtle text-warning-fg',
  DRAFT: 'bg-surface text-text-muted',
  SUBMITTED: 'bg-info-subtle text-primary',
  RULE_CHECK_FAILED: 'bg-danger-subtle text-danger',
  WAITING_COMPANY_CONFIRMATION: 'bg-warning-subtle text-warning-fg',
  WAITING_DOCUMENTS: 'bg-warning-subtle text-warning-fg',
  INVALIDATED: 'bg-surface text-text-muted',
  COMPLETED: 'bg-success-subtle text-success-fg',
};

const DECISION_META: Record<ReviewDecision, { icon: typeof CheckCircle; color: string }> = {
  APPROVED: { icon: CheckCircle, color: 'text-success-fg' },
  REJECTED: { icon: XCircle, color: 'text-danger' },
  REVISION_REQUIRED: { icon: RotateCcw, color: 'text-warning-fg' },
};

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
  icon: typeof Briefcase;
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

function formatDate(iso: string | null | undefined) {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

function formatDateTime(iso: string | null | undefined) {
  if (!iso) return '—';
  return new Date(iso).toLocaleString();
}

function formatRange(start: string | null, end: string | null) {
  if (!start && !end) return '—';
  return `${formatDate(start)} – ${formatDate(end)}`;
}

export function InternshipHistoryDetailPage() {
  const { t } = useTranslation('dashboard');
  const navigate = useNavigate();
  const { id } = useParams<{ id: string }>();
  const internshipId = Number(id);

  const [detail, setDetail] = useState<InternshipHistoryDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!internshipId) return;
    getInternshipHistoryDetail(internshipId)
      .then(setDetail)
      .catch((e) => setError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }, [internshipId]);

  if (loading) {
    return (
      <div className="rounded-card bg-card p-card-padding shadow-card">
        <p className="text-body-sm text-text-muted">{t('history.loading')}</p>
      </div>
    );
  }

  if (error || !detail) {
    return (
      <div className="rounded-card border border-border bg-danger-subtle p-card-padding shadow-card flex items-start gap-3">
        <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
        <p className="text-body-sm text-text-primary">{t('history.serverError')}</p>
      </div>
    );
  }

  const DecisionIcon = detail.reviewDecision ? DECISION_META[detail.reviewDecision].icon : null;
  const decisionColor = detail.reviewDecision ? DECISION_META[detail.reviewDecision].color : '';

  return (
    <div className="flex flex-col gap-section-gap pb-16">
      {/* Back link */}
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={() => navigate('/student/history')}
          className="flex items-center gap-1.5 text-body-sm text-text-muted hover:text-text-primary transition-colors"
        >
          <ArrowLeft size={16} />
          {t('history.backToList')}
        </button>
      </div>

      {/* Header card with title + status */}
      <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              <span className="rounded-badge bg-primary-subtle px-2.5 py-1 text-micro font-semibold text-primary">
                {detail.courseCode ?? '—'}
              </span>
              <p className="text-caption text-text-muted">
                {t('history.detail.submittedOn', { defaultValue: 'Submitted' })}: {formatDate(detail.submittedAt)}
              </p>
            </div>
            <h1 className="mt-2 text-h2 text-text-primary">{detail.title ?? '—'}</h1>
          </div>
          <span
            className={[
              'inline-flex shrink-0 items-center rounded-badge px-3 py-1 text-caption font-semibold',
              STATUS_STYLES[detail.status] ?? 'bg-surface text-text-muted',
            ].join(' ')}
          >
            {t(`history.status.${detail.status}`, detail.status)}
          </span>
        </div>
      </div>

      {/* Application Info */}
      <SectionCard icon={Briefcase} title={t('history.detail.applicationInfo')}>
        <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-3">
          <InfoField label={t('history.tableCourse')} value={detail.courseCode} />
          <InfoField label={t('history.detail.titleLabel')} value={detail.title} />
          <InfoField label={t('history.detail.periodLabel')} value={formatRange(detail.startDate, detail.endDate)} />
          <InfoField label={t('history.tableWorkingDays')} value={detail.workingDays} />
        </div>
      </SectionCard>

      {/* Company & Supervisor */}
      <SectionCard icon={Building2} title={t('history.detail.companySection')}>
        <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-3">
          <InfoField label={t('history.detail.companyLabel')} value={detail.companyName} />
          <InfoField label={t('history.detail.supervisorNameLabel')} value={detail.supervisorName} />
          <InfoField label={t('history.detail.supervisorEmailLabel')} value={detail.supervisorEmail} />
        </div>
      </SectionCard>

      {/* Documents */}
      <SectionCard icon={FileText} title={t('history.detail.documentsSection')}>
        {!detail.reportUploaded && !detail.resultUploaded ? (
          <p className="text-body-sm text-text-muted">{t('history.detail.noDocuments')}</p>
        ) : (
          <div className="space-y-3">
            {detail.reportUploaded && (
              <div className="flex items-center justify-between rounded-control border border-border bg-surface px-4 py-3">
                <div className="flex items-center gap-3">
                  <FileText size={16} className="text-primary" />
                  <div>
                    <p className="text-body-sm font-semibold text-text-primary">
                      {t('history.detail.reportLabel')}
                    </p>
                    {detail.reportFileName && (
                      <p className="text-caption text-text-muted">{detail.reportFileName}</p>
                    )}
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => void openHistoryDocument(internshipId, 'REPORT')}
                  className="text-body-sm font-semibold text-primary hover:underline"
                >
                  {t('history.detail.viewDocument')}
                </button>
              </div>
            )}
            {detail.resultUploaded && (
              <div className="flex items-center justify-between rounded-control border border-border bg-surface px-4 py-3">
                <div className="flex items-center gap-3">
                  <FileText size={16} className="text-primary" />
                  <div>
                    <p className="text-body-sm font-semibold text-text-primary">
                      {t('history.detail.resultLabel')}
                    </p>
                    {detail.resultFileName && (
                      <p className="text-caption text-text-muted">{detail.resultFileName}</p>
                    )}
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => void openHistoryDocument(internshipId, 'RESULT')}
                  className="text-body-sm font-semibold text-primary hover:underline"
                >
                  {t('history.detail.viewDocument')}
                </button>
              </div>
            )}
          </div>
        )}
      </SectionCard>

      {/* Coordinator Review */}
      {detail.reviewDecision ? (
        <SectionCard icon={ClipboardCheck} title={t('history.detail.reviewSection')}>
          <div className="flex items-start gap-3">
            {DecisionIcon && (
              <DecisionIcon size={18} className={`mt-0.5 shrink-0 ${decisionColor}`} />
            )}
            <div className="min-w-0 flex-1">
              <p className="text-body-sm font-semibold text-text-primary">
                {t(`history.decision.${detail.reviewDecision}`, detail.reviewDecision)}
              </p>
              {detail.reviewMessage && (
                <div className="mt-3 rounded-control bg-surface px-4 py-3">
                  <p className="text-body-sm text-text-secondary whitespace-pre-line">
                    {detail.reviewMessage}
                  </p>
                </div>
              )}
              <div className="mt-4 grid grid-cols-2 gap-x-6 gap-y-3 sm:grid-cols-2">
                <InfoField label={t('history.reviewerLabel')} value={detail.reviewerEmail} />
                <InfoField
                  label={t('history.reviewedAtLabel')}
                  value={formatDateTime(detail.reviewedAt)}
                />
              </div>
            </div>
          </div>
        </SectionCard>
      ) : (
        <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
          <p className="text-body-sm text-text-muted">{t('history.detail.noReview')}</p>
        </div>
      )}
    </div>
  );
}
