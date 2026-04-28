import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { BarChart2, AlertTriangle, Download } from 'lucide-react';
import { getInternshipStatistics, exportStatisticsToCsv } from '../../features/statistics/api';
import { StatSummaryCard } from '../../features/statistics/components/StatSummaryCard';
import { HorizontalBarChart } from '../../features/statistics/components/HorizontalBarChart';
import { StatisticsFilterBar } from '../../features/statistics/components/StatisticsFilterBar';
import type { StatisticsFilter } from '../../features/statistics/types';

export function CoordinatorStatisticsPage() {
  const { t } = useTranslation('statistics');
  const [filter, setFilter] = useState<Partial<StatisticsFilter>>({});

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['coordinator-statistics', filter],
    queryFn: () => getInternshipStatistics(filter),
  });

  const courseItems = (data?.courseCodeBreakdown ?? []).map((r) => ({
    label: r.courseCode,
    count: r.count,
  }));

  const statusItems = (data?.statusBreakdown ?? [])
    .filter((r) => r.status !== 'DRAFT')
    .map((r) => ({ label: r.status, count: r.count }))
    .sort((a, b) => b.count - a.count);

  return (
    <div className="mx-auto max-w-6xl space-y-6 pb-16">
      {/* Header */}
      <header className="flex items-start justify-between gap-4 flex-wrap">
        <div>
          <h1 className="text-h1 text-primary flex items-center gap-2">
            <BarChart2 size={26} />
            {t('pageTitle')}
          </h1>
          <p className="mt-1 text-body-sm text-text-secondary">{t('pageSubtitle')}</p>
        </div>

        <div className="flex gap-2 items-center">
          <button
            type="button"
            disabled={!data}
            onClick={() => data && exportStatisticsToCsv(data)}
            className="flex items-center gap-1.5 rounded-control bg-primary px-4 py-2 text-body-sm font-semibold text-white hover:bg-primary/90 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            <Download size={14} />
            {t('exportCsv')}
          </button>
        </div>
      </header>

      {/* Filters */}
      <StatisticsFilterBar onApply={setFilter} />

      {/* Loading */}
      {isLoading && (
        <div className="rounded-card bg-card border border-border shadow-card p-card-padding text-center">
          <p className="text-body-sm text-text-muted">{t('loading')}</p>
        </div>
      )}

      {/* Error */}
      {isError && (
        <div className="rounded-card bg-danger-subtle border border-danger/20 p-card-padding flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">
            {(error as Error)?.message ?? t('error')}
          </p>
        </div>
      )}

      {/* Empty state */}
      {!isLoading && !isError && data && data.total === 0 && (
        <div className="rounded-card bg-card border border-border shadow-card p-card-padding text-center">
          <p className="text-body-sm text-text-muted">{t('empty')}</p>
        </div>
      )}

      {/* Content */}
      {data && data.total > 0 && (
        <>
          {/* Summary cards */}
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
            <StatSummaryCard
              label={t('card.total')}
              value={data.total}
              accent="default"
            />
            <StatSummaryCard
              label={t('card.approvalRate')}
              value={`${data.approvalRate}%`}
              sub={`${data.approvedCount + data.completedCount} / ${data.total - data.draftCount} ${t('card.approved').toLowerCase()}`}
              accent="success"
            />
            <StatSummaryCard
              label={t('card.complianceScore')}
              value={`${data.complianceScore}%`}
              sub={`${data.internshipsWithViolations} ${t('card.withViolations').toLowerCase()}`}
              accent={data.complianceScore >= 80 ? 'success' : 'warning'}
            />
            <StatSummaryCard
              label={t('card.violations')}
              value={data.totalRuleViolations}
              accent={data.totalRuleViolations > 0 ? 'danger' : 'success'}
            />
          </div>

          {/* Charts row */}
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
            {/* Course breakdown */}
            <div className="rounded-card bg-card border border-border shadow-card p-6 space-y-4">
              <div>
                <h2 className="text-h3 text-text-primary">{t('section.courseBreakdown')}</h2>
                <p className="text-caption text-text-muted mt-0.5">{t('section.courseBreakdownSub')}</p>
              </div>
              <HorizontalBarChart items={courseItems} colorClass="bg-primary" />
            </div>

            {/* Status breakdown */}
            <div className="rounded-card bg-card border border-border shadow-card p-6 space-y-4">
              <div>
                <h2 className="text-h3 text-text-primary">{t('section.statusBreakdown')}</h2>
                <p className="text-caption text-text-muted mt-0.5">{t('section.statusBreakdownSub')}</p>
              </div>
              <HorizontalBarChart items={statusItems} colorClass="bg-success" />
            </div>
          </div>

          {/* Compliance detail */}
          <div className="rounded-card bg-card border border-border shadow-card p-6">
            <div className="mb-4">
              <h2 className="text-h3 text-text-primary">{t('section.compliance')}</h2>
              <p className="text-caption text-text-muted mt-0.5">{t('section.complianceSub')}</p>
            </div>
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
              <StatSummaryCard label={t('card.approved')} value={data.approvedCount} accent="success" />
              <StatSummaryCard label={t('card.completed')} value={data.completedCount} accent="info" />
              <StatSummaryCard label={t('card.rejected')} value={data.rejectedCount} accent="danger" />
              <StatSummaryCard label={t('card.underReview')} value={data.underReviewCount} accent="warning" />
            </div>
          </div>
        </>
      )}
    </div>
  );
}
