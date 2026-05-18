import { useTranslation } from 'react-i18next';
import { useQuery } from '@tanstack/react-query';
import { Navigate, useLocation, useParams } from 'react-router-dom';
import {
  AlignLeft,
  Inbox,
  ListChecks,
  Star,
} from 'lucide-react';
import { listSurveys, getSurveyStatistics } from '../services/surveyApi';
import type { SurveySummary, QuestionStatistics, QuestionType } from '../types/survey';

function questionIcon(type: QuestionType) {
  if (type === 'RATING') return <Star size={13} />;
  if (type === 'MULTIPLE_CHOICE') return <ListChecks size={13} />;
  return <AlignLeft size={13} />;
}

function RatingBar({ star, count, total }: { star: number; count: number; total: number }) {
  const pct = total > 0 ? Math.round((count / total) * 100) : 0;

  return (
    <div className="grid grid-cols-[2.5rem_minmax(0,1fr)_4rem] items-center gap-3">
      <div className="flex items-center gap-1 text-body-sm text-text-secondary">
        <span>{star}</span>
        <Star size={12} className="text-warning" fill="currentColor" />
      </div>
      <div className="h-2 overflow-hidden rounded-badge bg-surface-muted">
        <div
          className="h-full rounded-badge bg-warning transition-all"
          style={{ width: `${pct}%` }}
        />
      </div>
      <span className="text-right text-body-sm text-text-muted">{count}</span>
    </div>
  );
}

function ChoiceBar({ label, count, total }: { label: string; count: number; total: number }) {
  const pct = total > 0 ? Math.round((count / total) * 100) : 0;

  return (
    <div className="space-y-2">
      <div className="flex items-center justify-between gap-3 text-body-sm">
        <span className="min-w-0 truncate text-text-primary">{label}</span>
        <span className="shrink-0 text-text-muted">
          {count} ({pct}%)
        </span>
      </div>
      <div className="h-2 overflow-hidden rounded-badge bg-surface-muted">
        <div
          className="h-full rounded-badge bg-primary transition-all"
          style={{ width: `${pct}%` }}
        />
      </div>
    </div>
  );
}

function QuestionCard({ q, index }: { q: QuestionStatistics; index: number }) {
  const { t } = useTranslation('survey');

  return (
    <article
      className={[
        'rounded-card border border-border bg-card p-card-padding shadow-sm',
        q.archived ? 'opacity-60' : '',
      ].join(' ')}
    >
      <div className="mb-5 flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="min-w-0">
          <div className="mb-2 flex flex-wrap items-center gap-2">
            <span className="text-caption font-semibold text-text-muted">#{index + 1}</span>
            <span className="inline-flex items-center gap-1.5 rounded-badge border border-border bg-surface px-2.5 py-1 text-caption text-text-secondary">
              {questionIcon(q.questionType)}
              {t(`admin.questions.type.${q.questionType}`)}
            </span>
            {q.archived && (
              <span className="rounded-badge bg-surface-muted px-2.5 py-1 text-caption text-text-muted">
                {t('statistics.archivedBadge')}
              </span>
            )}
          </div>
          <h3 className="text-h4 text-text-primary">{q.questionText}</h3>
        </div>

        <div className="shrink-0 rounded-control bg-surface px-3 py-2 text-right">
          <p className="text-h4 text-text-primary">{q.answerCount}</p>
          <p className="text-caption text-text-muted">
            {t('statistics.question.responses', { count: q.answerCount })}
          </p>
        </div>
      </div>

      {q.questionType === 'RATING' && (
        <div className="space-y-4">
          <div className="flex flex-wrap items-center gap-3 rounded-control bg-surface px-4 py-3">
            <span className="text-3xl font-bold text-text-primary">
              {q.averageRating?.toFixed(1) ?? '0.0'}
            </span>
            <div className="flex gap-0.5">
              {[1, 2, 3, 4, 5].map(s => (
                <Star
                  key={s}
                  size={18}
                  className="text-warning"
                  fill={
                    q.averageRating !== undefined && s <= Math.round(q.averageRating)
                      ? 'currentColor'
                      : 'none'
                  }
                />
              ))}
            </div>
            <span className="text-body-sm text-text-muted">
              {t('statistics.question.averageRating')}
            </span>
          </div>
          <div className="space-y-2">
            {[5, 4, 3, 2, 1].map(star => (
              <RatingBar
                key={star}
                star={star}
                count={q.ratingDistribution?.[String(star)] ?? 0}
                total={q.answerCount}
              />
            ))}
          </div>
        </div>
      )}

      {q.questionType === 'MULTIPLE_CHOICE' && (
        <div className="space-y-4">
          {q.optionDistribution && Object.keys(q.optionDistribution).length > 0 ? (
            Object.entries(q.optionDistribution).map(([label, count]) => (
              <ChoiceBar key={label} label={label} count={count} total={q.answerCount} />
            ))
          ) : (
            <p className="rounded-control bg-surface px-4 py-3 text-body-sm text-text-muted">
              {t('statistics.noData')}
            </p>
          )}
        </div>
      )}

      {q.questionType === 'TEXT' && (
        <div>
          {!q.textAnswers || q.textAnswers.length === 0 ? (
            <p className="rounded-control bg-surface px-4 py-3 text-body-sm text-text-muted">
              {t('statistics.question.noTextAnswers')}
            </p>
          ) : (
            <div className="space-y-3">
              <p className="text-body-sm font-medium text-text-secondary">
                {t('statistics.question.textAnswers')}
              </p>
              {q.textAnswers.map((text, i) => (
                <div
                  key={`${q.questionId}-${i}`}
                  className="rounded-control border border-border bg-surface px-4 py-3 text-body-sm text-text-primary"
                >
                  {text}
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </article>
  );
}

function LoadingCard() {
  return (
    <div className="flex h-48 items-center justify-center rounded-card border border-border bg-card shadow-sm">
      <div className="h-8 w-8 animate-spin rounded-full border-b-2 border-primary" />
    </div>
  );
}

export function SurveyStatisticsPage() {
  const { t } = useTranslation('survey');
  const { surveyId: surveyIdParam } = useParams<{ surveyId: string }>();
  const location = useLocation();
  const surveyBasePath = location.pathname.startsWith('/coordinator')
    ? '/coordinator/surveys'
    : '/admin/surveys';

  const parsedSurveyId = Number(surveyIdParam);
  const surveyId = Number.isFinite(parsedSurveyId) && parsedSurveyId > 0 ? parsedSurveyId : null;

  const { data: surveys = [], isLoading: surveysLoading } = useQuery<SurveySummary[]>({
    queryKey: ['admin-surveys'],
    queryFn: listSurveys,
  });

  const selectedSummary = surveys.find(s => s.id === surveyId);

  const {
    data: statistics,
    isLoading: statsLoading,
    isError: statsError,
  } = useQuery({
    queryKey: ['survey-statistics', surveyId],
    queryFn: () => getSurveyStatistics(surveyId!),
    enabled: !!surveyId,
  });

  if (!surveyId) {
    return <Navigate to={surveyBasePath} replace />;
  }

  if (surveysLoading || statsLoading) {
    return <LoadingCard />;
  }

  if (!selectedSummary) {
    return (
      <div className="flex min-h-[24rem] flex-col items-center justify-center rounded-card border border-border bg-card p-12 text-center shadow-sm">
        <Inbox size={36} className="mb-3 text-text-muted opacity-40" />
        <h1 className="text-h3 text-text-primary">{t('statistics.notFoundTitle')}</h1>
        <p className="mt-2 max-w-md text-body-sm text-text-muted">
          {t('statistics.notFoundDescription')}
        </p>
      </div>
    );
  }

  if (statsError || !statistics) {
    return (
      <div className="flex min-h-[24rem] flex-col items-center justify-center rounded-card border border-border bg-card p-12 text-center shadow-sm">
        <Inbox size={36} className="mb-3 text-text-muted opacity-40" />
        <h1 className="text-h3 text-text-primary">{t('statistics.title')}</h1>
        <p className="mt-2 max-w-md text-body-sm text-text-muted">{t('statistics.loadError')}</p>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <section className="flex flex-col gap-3 border-b border-border pb-4 md:flex-row md:items-end md:justify-between">
        <div className="min-w-0">
          <h2 className="text-h3 text-text-primary">{t('admin.questions.title')}</h2>
          <div className="mt-2 flex flex-wrap items-center gap-2">
            <span
              className={[
                'rounded-badge px-2.5 py-1 text-caption font-semibold',
                selectedSummary.active
                  ? 'bg-success-subtle text-success-fg'
                  : 'bg-surface-muted text-text-muted',
              ].join(' ')}
            >
              {selectedSummary.active
                ? t('admin.status.published')
                : t('admin.status.draft')}
            </span>
            <span className="rounded-badge border border-border bg-surface px-2.5 py-1 text-caption text-text-secondary">
              {t('admin.table.period')} #{statistics.academicPeriodId}
            </span>
          </div>
        </div>

        <dl className="flex flex-wrap gap-x-5 gap-y-1 text-body-sm md:justify-end">
          <div className="flex items-baseline gap-1.5">
            <dt className="text-text-muted">{t('statistics.totalSubmissions')}</dt>
            <dd className="font-semibold text-text-primary">{statistics.totalSubmissions}</dd>
          </div>
          <div className="flex items-baseline gap-1.5">
            <dt className="text-text-muted">{t('admin.questions.title')}</dt>
            <dd className="font-semibold text-text-primary">{statistics.questions.length}</dd>
          </div>
        </dl>
      </section>

      {statistics.totalSubmissions === 0 ? (
        <div className="flex flex-col items-center gap-3 rounded-card border border-border bg-card p-12 text-center shadow-sm">
          <Inbox size={36} className="text-text-muted opacity-40" />
          <p className="text-body-sm text-text-muted">{t('statistics.noData')}</p>
        </div>
      ) : (
        <section className="space-y-4">
          {statistics.questions.map((q: QuestionStatistics, index: number) => (
            <QuestionCard key={q.questionId} q={q} index={index} />
          ))}
        </section>
      )}
    </div>
  );
}
