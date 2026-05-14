import type { ReactNode } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useQueries, useQuery } from '@tanstack/react-query';
import {
  BarChart2,
  CalendarDays,
  CheckCircle2,
  ChevronRight,
  ClipboardList,
  Clock3,
  FileQuestion,
  Inbox,
  ShieldCheck,
} from 'lucide-react';
import { getInternshipHistory, type InternshipHistoryItem } from '../../../services/studentHistory';
import { getSurveyStatus } from '../services/surveyApi';
import type { SurveyStatus } from '../types/survey';

type CompletedInternship = InternshipHistoryItem & { academicPeriodId: number };

function SummaryTile({
  label,
  value,
  icon,
  tone = 'primary',
}: {
  label: string;
  value: number;
  icon: ReactNode;
  tone?: 'primary' | 'success' | 'muted';
}) {
  const toneClass = {
    primary: 'bg-primary-subtle text-primary',
    success: 'bg-success-subtle text-success-fg',
    muted: 'bg-surface-muted text-text-muted',
  }[tone];

  return (
    <div className="rounded-card border border-border bg-card p-5 shadow-card">
      <div className="flex items-center gap-4">
        <div className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-control ${toneClass}`}>
          {icon}
        </div>
        <div>
          <p className="text-caption text-text-muted">{label}</p>
          <p className="text-h2 text-text-primary">{value}</p>
        </div>
      </div>
    </div>
  );
}

function StatusRow({
  label,
  value,
  tone = 'muted',
}: {
  label: string;
  value: number;
  tone?: 'primary' | 'success' | 'muted';
}) {
  const toneClass = {
    primary: 'bg-primary-subtle text-primary',
    success: 'bg-success-subtle text-success-fg',
    muted: 'bg-surface-muted text-text-muted',
  }[tone];

  return (
    <div className="flex items-center justify-between gap-3 py-3">
      <span className="text-body-sm text-text-secondary">{label}</span>
      <span className={`rounded-badge px-2.5 py-1 text-caption font-semibold ${toneClass}`}>
        {value}
      </span>
    </div>
  );
}

function SurveyCard({
  internship,
  status,
  isLoading,
}: {
  internship: CompletedInternship;
  status?: SurveyStatus;
  isLoading: boolean;
}) {
  const { t } = useTranslation('survey');
  const navigate = useNavigate();
  const internshipTitle =
    internship.title ?? `${t('student.surveys.internshipLabel')} #${internship.internshipId}`;
  const periodLabel = `${t('admin.table.period')} #${internship.academicPeriodId}`;
  const deadlineLabel = status?.responseEditDeadline
    ? `${t('student.surveys.deadlineLabel')}: ${status.responseEditDeadline}`
    : t('student.surveys.noDeadline');

  if (isLoading) {
    return (
      <div className="animate-pulse rounded-card border border-border bg-card p-5 shadow-card">
        <div className="flex gap-4">
          <div className="h-11 w-11 shrink-0 rounded-control bg-surface-muted" />
          <div className="min-w-0 flex-1 space-y-3">
            <div className="h-4 w-1/2 rounded bg-surface-muted" />
            <div className="h-3 w-1/3 rounded bg-surface-muted" />
            <div className="h-3 w-2/3 rounded bg-surface-muted" />
          </div>
        </div>
      </div>
    );
  }

  if (!status?.surveyExists) {
    return (
      <article className="rounded-card border border-border bg-card p-5 shadow-card">
        <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
          <div className="flex min-w-0 gap-4">
            <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-control bg-surface-muted text-text-muted">
              <FileQuestion size={18} />
            </div>
            <div className="min-w-0">
              <p className="truncate text-h4 text-text-primary">{internshipTitle}</p>
              <div className="mt-1 flex flex-wrap items-center gap-x-3 gap-y-1 text-caption text-text-muted">
                {internship.courseCode && <span>{internship.courseCode}</span>}
                <span className="inline-flex items-center gap-1">
                  <CalendarDays size={12} />
                  {periodLabel}
                </span>
              </div>
              <p className="mt-3 text-body-sm text-text-muted">
                {t('student.surveys.noSurveyForPeriod')}
              </p>
            </div>
          </div>
          <span className="w-fit shrink-0 rounded-badge bg-surface-muted px-3 py-1 text-caption font-semibold text-text-muted">
            {t('student.surveys.statusUnavailable')}
          </span>
        </div>
      </article>
    );
  }

  if (status.alreadySubmitted) {
    return (
      <button
        type="button"
        onClick={() =>
          navigate(`/student/surveys/${status.surveyId}?internshipId=${internship.internshipId}`)
        }
        className="group w-full rounded-card border border-success-border bg-card p-5 text-left shadow-card transition-all hover:border-success hover:shadow-md"
      >
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div className="flex min-w-0 gap-4">
            <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-control bg-success-subtle text-success-fg">
              <CheckCircle2 size={18} />
            </div>
            <div className="min-w-0">
              <p className="truncate text-h4 text-text-primary">
                {status.surveyTitle ?? t('student.pending.title')}
              </p>
              <p className="mt-1 truncate text-body-sm text-text-secondary">{internshipTitle}</p>
              <div className="mt-2 flex flex-wrap items-center gap-x-3 gap-y-1 text-caption text-text-muted">
                {internship.courseCode && <span>{internship.courseCode}</span>}
                <span className="inline-flex items-center gap-1">
                  <CalendarDays size={12} />
                  {periodLabel}
                </span>
                <span>{deadlineLabel}</span>
              </div>
            </div>
          </div>
          <span className="inline-flex w-fit shrink-0 items-center gap-2 rounded-control border border-success-border bg-success-subtle px-4 py-2 text-button text-success-fg transition-colors group-hover:bg-success group-hover:text-white">
            {status.editable
              ? t('student.surveys.editAction')
              : t('student.surveys.viewAction')}
            <ChevronRight size={16} />
          </span>
        </div>
      </button>
    );
  }

  if (!status.editable) {
    return (
      <article className="rounded-card border border-border bg-card p-5 shadow-card">
        <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
          <div className="flex min-w-0 gap-4">
            <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-control bg-surface-muted text-text-muted">
              <Clock3 size={18} />
            </div>
            <div className="min-w-0">
              <p className="truncate text-h4 text-text-primary">
                {status.surveyTitle ?? t('student.pending.title')}
              </p>
              <p className="mt-1 truncate text-body-sm text-text-secondary">{internshipTitle}</p>
              <div className="mt-2 flex flex-wrap items-center gap-x-3 gap-y-1 text-caption text-text-muted">
                {internship.courseCode && <span>{internship.courseCode}</span>}
                <span className="inline-flex items-center gap-1">
                  <CalendarDays size={12} />
                  {periodLabel}
                </span>
                <span>{deadlineLabel}</span>
              </div>
              <p className="mt-3 text-body-sm text-text-muted">
                {t('student.surveys.deadlinePassed')}
              </p>
            </div>
          </div>
          <span className="w-fit shrink-0 rounded-badge bg-surface-muted px-3 py-1 text-caption font-semibold text-text-muted">
            {t('student.surveys.statusLocked')}
          </span>
        </div>
      </article>
    );
  }

  return (
    <button
      type="button"
      onClick={() =>
        navigate(`/student/surveys/${status.surveyId}?internshipId=${internship.internshipId}`)
      }
      className="group w-full rounded-card border border-primary/40 bg-card p-5 text-left shadow-card transition-all hover:border-primary hover:shadow-md"
    >
      <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex min-w-0 gap-4">
          <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
            <ClipboardList size={18} />
          </div>
          <div className="min-w-0">
            <div className="flex flex-wrap items-center gap-2">
              <p className="truncate text-h4 text-text-primary">
                {status.surveyTitle ?? t('student.pending.title')}
              </p>
              <span className="rounded-badge bg-primary-subtle px-2.5 py-1 text-caption font-semibold text-primary">
                {t('student.surveys.statusReady')}
              </span>
            </div>
            <p className="mt-1 truncate text-body-sm text-text-secondary">{internshipTitle}</p>
            <div className="mt-2 flex flex-wrap items-center gap-x-3 gap-y-1 text-caption text-text-muted">
              {internship.courseCode && <span>{internship.courseCode}</span>}
              <span className="inline-flex items-center gap-1">
                <CalendarDays size={12} />
                {periodLabel}
              </span>
              <span className="inline-flex items-center gap-1 text-primary">
                <ShieldCheck size={12} />
                {t('student.form.subtitle')}
              </span>
              <span>{deadlineLabel}</span>
            </div>
          </div>
        </div>

        <span className="inline-flex w-fit shrink-0 items-center gap-2 rounded-control bg-primary px-4 py-2 text-button text-white transition-colors group-hover:bg-primary-hover">
          {t('student.pending.action')}
          <ChevronRight size={16} />
        </span>
      </div>
    </button>
  );
}

export function StudentSurveysPage() {
  const { t } = useTranslation('survey');

  const { data: history = [], isLoading } = useQuery({
    queryKey: ['student-history-for-surveys'],
    queryFn: getInternshipHistory,
  });

  const completed = history.filter(
    (item): item is CompletedInternship =>
      item.status === 'COMPLETED' && item.academicPeriodId !== null
  );

  const statusQueries = useQueries({
    queries: completed.map(internship => ({
      queryKey: ['survey-status', internship.internshipId, internship.academicPeriodId],
      queryFn: (): Promise<SurveyStatus> =>
        getSurveyStatus(internship.internshipId, internship.academicPeriodId),
      enabled: !isLoading,
    })),
  });

  const surveyItems = completed.map((internship, index) => ({
    internship,
    status: statusQueries[index]?.data as SurveyStatus | undefined,
    isLoading: statusQueries[index]?.isLoading ?? false,
  }));

  const statusLoading = statusQueries.some(query => query.isLoading);
  const pendingCount = surveyItems.filter(
    item => item.status?.surveyExists && !item.status.alreadySubmitted && item.status.editable
  ).length;
  const submittedCount = surveyItems.filter(item => item.status?.alreadySubmitted).length;
  const lockedCount = surveyItems.filter(
    item => item.status?.surveyExists && !item.status.alreadySubmitted && !item.status.editable
  ).length;
  const unavailableCount = surveyItems.filter(item => item.status && !item.status.surveyExists).length;

  return (
    <div className="mx-auto max-w-6xl space-y-6 px-2 py-4">
      <header className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex items-start gap-3">
          <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
            <ClipboardList size={21} />
          </div>
          <div>
            <h1 className="text-h2 text-text-primary">{t('student.surveys.pageTitle')}</h1>
          </div>
        </div>
      </header>

      <section className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <SummaryTile
          label={t('student.surveys.summaryCompleted')}
          value={completed.length}
          icon={<ClipboardList size={19} />}
        />
        <SummaryTile
          label={t('student.surveys.summaryPending')}
          value={statusLoading ? 0 : pendingCount}
          icon={<Clock3 size={19} />}
        />
        <SummaryTile
          label={t('student.surveys.summarySubmitted')}
          value={statusLoading ? 0 : submittedCount}
          icon={<CheckCircle2 size={19} />}
          tone="success"
        />
      </section>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_20rem]">
        <main className="min-w-0 space-y-4">
          <div className="flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
            <div>
              <h2 className="text-h3 text-text-primary">{t('student.surveys.listTitle')}</h2>
              <p className="text-body-sm text-text-muted">
                {completed.length} {t('student.surveys.internshipLabel').toLowerCase()}
              </p>
            </div>
            {!statusLoading && pendingCount > 0 && (
              <span className="w-fit rounded-badge bg-primary-subtle px-3 py-1 text-caption font-semibold text-primary">
                {t('student.surveys.pendingHint', { count: pendingCount })}
              </span>
            )}
          </div>

          {isLoading && (
            <div className="space-y-3">
              {[1, 2, 3].map(i => (
                <div
                  key={i}
                  className="animate-pulse rounded-card border border-border bg-card p-5 shadow-card"
                >
                  <div className="flex gap-4">
                    <div className="h-11 w-11 shrink-0 rounded-control bg-surface-muted" />
                    <div className="min-w-0 flex-1 space-y-3">
                      <div className="h-4 w-1/2 rounded bg-surface-muted" />
                      <div className="h-3 w-1/3 rounded bg-surface-muted" />
                      <div className="h-3 w-2/3 rounded bg-surface-muted" />
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {!isLoading && completed.length === 0 && (
            <div className="flex min-h-[20rem] flex-col items-center justify-center gap-3 rounded-card border border-border bg-card p-12 text-center shadow-card">
              <Inbox size={42} className="text-text-muted opacity-40" />
              <p className="text-body text-text-muted">{t('student.surveys.noCompleted')}</p>
            </div>
          )}

          {!isLoading && completed.length > 0 && (
            <div className="space-y-3">
              {surveyItems.map(item => (
                <SurveyCard
                  key={item.internship.internshipId}
                  internship={item.internship}
                  status={item.status}
                  isLoading={item.isLoading}
                />
              ))}
            </div>
          )}
        </main>

        <aside className="space-y-4">
          <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
            <div className="mb-2 flex items-center gap-3">
              <div className="flex h-9 w-9 items-center justify-center rounded-control bg-primary-subtle text-primary">
                <BarChart2 size={17} />
              </div>
              <h2 className="text-h4 text-text-primary">{t('student.surveys.statusSummary')}</h2>
            </div>
            <div className="divide-y divide-border">
              <StatusRow
                label={t('student.surveys.summaryPending')}
                value={statusLoading ? 0 : pendingCount}
                tone="primary"
              />
              <StatusRow
                label={t('student.surveys.summarySubmitted')}
                value={statusLoading ? 0 : submittedCount}
                tone="success"
              />
              <StatusRow
                label={t('student.surveys.summaryUnavailable')}
                value={statusLoading ? 0 : unavailableCount + lockedCount}
              />
            </div>
          </section>

          <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
            <div className="flex items-start gap-3">
              <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-control bg-success-subtle text-success-fg">
                <ShieldCheck size={17} />
              </div>
              <div>
                <h2 className="text-h4 text-text-primary">{t('student.surveys.privacyTitle')}</h2>
                <p className="mt-2 text-body-sm text-text-muted">{t('student.surveys.privacyText')}</p>
              </div>
            </div>
          </section>
        </aside>
      </div>
    </div>
  );
}
