import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useQuery } from '@tanstack/react-query';
import {
  AlignLeft,
  BarChart2,
  ClipboardList,
  Inbox,
  ListChecks,
  MessageSquareText,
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

function SummaryTile({
  label,
  value,
  icon,
}: {
  label: string;
  value: string | number;
  icon: React.ReactNode;
}) {
  return (
    <div className="rounded-card border border-border bg-card p-4 shadow-sm">
      <div className="flex items-center gap-3">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
          {icon}
        </div>
        <div>
          <p className="text-caption text-text-muted">{label}</p>
          <p className="text-h3 text-text-primary">{value}</p>
        </div>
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

export function SurveyStatisticsPage() {
  const { t } = useTranslation('survey');
  const [selectedSurveyId, setSelectedSurveyId] = useState<number | null>(null);
  const [filterPeriod, setFilterPeriod] = useState<string>('');

  const { data: surveys = [], isLoading: surveysLoading } = useQuery<SurveySummary[]>({
    queryKey: ['admin-surveys'],
    queryFn: listSurveys,
  });

  const filteredSurveys = filterPeriod
    ? surveys.filter((s: SurveySummary) => String(s.academicPeriodId) === filterPeriod)
    : surveys;

  const selectedSurveyIsVisible = filteredSurveys.some(s => s.id === selectedSurveyId);
  const effectiveSurveyId = selectedSurveyIsVisible
    ? selectedSurveyId
    : filteredSurveys[0]?.id ?? null;

  const { data: statistics, isLoading: statsLoading } = useQuery({
    queryKey: ['survey-statistics', effectiveSurveyId],
    queryFn: () => getSurveyStatistics(effectiveSurveyId!),
    enabled: !!effectiveSurveyId,
  });

  const uniquePeriods: number[] = [
    ...new Set(surveys.map((s: SurveySummary) => s.academicPeriodId)),
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 rounded-card border border-border bg-card p-card-padding shadow-sm lg:flex-row lg:items-center lg:justify-between">
        <div className="flex items-start gap-3">
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
            <BarChart2 size={20} />
          </div>
          <div>
            <h1 className="text-h3 text-text-primary">{t('statistics.title')}</h1>
          </div>
        </div>

        <div className="flex flex-col gap-form-label-gap sm:min-w-64">
          <label className="text-label text-text-primary">{t('statistics.filterPeriod')}</label>
          <select
            className="h-11 rounded-control border border-border bg-surface px-control-padding-x text-body-sm text-text-primary focus:outline-none focus:shadow-focus"
            value={filterPeriod}
            onChange={e => {
              setFilterPeriod(e.target.value);
              setSelectedSurveyId(null);
            }}
          >
            <option value="">{t('statistics.filterAll')}</option>
            {uniquePeriods.map((p: number) => (
              <option key={p} value={String(p)}>
                {t('admin.table.period')} #{p}
              </option>
            ))}
          </select>
        </div>
      </div>

      {surveysLoading ? (
        <div className="flex h-48 items-center justify-center rounded-card border border-border bg-card shadow-sm">
          <div className="h-8 w-8 animate-spin rounded-full border-b-2 border-primary" />
        </div>
      ) : (
        <div className="grid grid-cols-1 gap-6 xl:grid-cols-[20rem_minmax(0,1fr)]">
          <aside className="rounded-card border border-border bg-card shadow-sm">
            <div className="border-b border-border px-card-padding py-4">
              <h2 className="text-h4 text-text-primary">{t('nav.survey')}</h2>
              <p className="mt-1 text-caption text-text-muted">
                {filteredSurveys.length} {t('statistics.survey').toLowerCase()}
              </p>
            </div>

            <div className="divide-y divide-border">
              {filteredSurveys.length === 0 ? (
                <div className="flex flex-col items-center gap-3 px-card-padding py-12 text-center">
                  <Inbox size={32} className="text-text-muted opacity-40" />
                  <p className="text-body-sm text-text-muted">{t('admin.noSurveys')}</p>
                </div>
              ) : (
                filteredSurveys.map((s: SurveySummary) => {
                  const selected = effectiveSurveyId === s.id;

                  return (
                    <button
                      key={s.id}
                      type="button"
                      onClick={() => setSelectedSurveyId(s.id)}
                      className={[
                        'w-full px-card-padding py-4 text-left transition-colors',
                        selected ? 'bg-primary-subtle' : 'hover:bg-surface-muted',
                      ].join(' ')}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div className="min-w-0">
                          <p
                            className={[
                              'truncate text-body-sm font-semibold',
                              selected ? 'text-primary' : 'text-text-primary',
                            ].join(' ')}
                          >
                            {s.title}
                          </p>
                          <p className="mt-1 text-caption text-text-muted">
                            {t('admin.table.period')} #{s.academicPeriodId}
                          </p>
                        </div>
                        <span
                          className={[
                            'shrink-0 rounded-badge px-2.5 py-1 text-caption font-semibold',
                            s.submissionCount > 0
                              ? 'bg-success-subtle text-success-fg'
                              : 'bg-surface-muted text-text-muted',
                          ].join(' ')}
                        >
                          {s.submissionCount}
                        </span>
                      </div>
                    </button>
                  );
                })
              )}
            </div>
          </aside>

          <main className="min-w-0">
            {!effectiveSurveyId ? (
              <div className="flex min-h-[24rem] flex-col items-center justify-center rounded-card border border-border bg-card p-12 text-center shadow-sm">
                <ClipboardList size={40} className="mb-3 text-text-muted opacity-40" />
                <p className="text-body text-text-muted">{t('statistics.selectSurvey')}</p>
              </div>
            ) : statsLoading ? (
              <div className="flex h-48 items-center justify-center rounded-card border border-border bg-card shadow-sm">
                <div className="h-8 w-8 animate-spin rounded-full border-b-2 border-primary" />
              </div>
            ) : !statistics ? null : (
              <div className="space-y-6">
                <section className="rounded-card border border-border bg-card p-card-padding shadow-sm">
                  <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
                    <div className="min-w-0">
                      <p className="text-caption font-semibold uppercase text-text-muted">
                        {t('statistics.survey')}
                      </p>
                      <h2 className="mt-1 truncate text-h2 text-text-primary">
                        {statistics.surveyTitle}
                      </h2>
                    </div>
                  </div>
                </section>

                <section className="grid grid-cols-1 gap-4 md:grid-cols-3">
                  <SummaryTile
                    label={t('statistics.totalSubmissions')}
                    value={statistics.totalSubmissions}
                    icon={<MessageSquareText size={18} />}
                  />
                  <SummaryTile
                    label={t('statistics.filterPeriod')}
                    value={`#${statistics.academicPeriodId}`}
                    icon={<ClipboardList size={18} />}
                  />
                  <SummaryTile
                    label={t('admin.questions.title')}
                    value={statistics.questions.length}
                    icon={<ListChecks size={18} />}
                  />
                </section>

                {statistics.totalSubmissions === 0 ? (
                  <div className="flex flex-col items-center gap-3 rounded-card border border-border bg-card p-12 text-center shadow-sm">
                    <Inbox size={36} className="text-text-muted opacity-40" />
                    <p className="text-body-sm text-text-muted">{t('statistics.noData')}</p>
                  </div>
                ) : (
                  <section className="space-y-4">
                    <div className="flex items-center justify-between">
                      <h2 className="text-h3 text-text-primary">{t('admin.questions.title')}</h2>
                    </div>
                    {statistics.questions.map((q: QuestionStatistics, index: number) => (
                      <QuestionCard key={q.questionId} q={q} index={index} />
                    ))}
                  </section>
                )}
              </div>
            )}
          </main>
        </div>
      )}
    </div>
  );
}
