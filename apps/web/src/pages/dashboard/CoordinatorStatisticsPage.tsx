import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { BarChart2, AlertTriangle, Download, FileDown } from 'lucide-react';
import { getInternshipStatistics, exportStatisticsToCsv } from '../../features/statistics/api';
import { exportStatisticsToPdf } from '../../features/statistics/pdf';
import { getCompanies, getCompanySectors } from '../../features/company/api';
import { mergeDefaultCompanySectors } from '../../features/company/sectors';
import { HorizontalBarChart } from '../../features/statistics/components/HorizontalBarChart';
import { StatisticsFilterBar } from '../../features/statistics/components/StatisticsFilterBar';
import { DonutChart } from '../../features/statistics/components/DonutChart';
import type { StatisticsFilter } from '../../features/statistics/types';

const DONUT_COLORS = ['#3830A1', '#0284c7', '#16a34a', '#d97706', '#7c3aed'];

const DEPT_LABELS: Record<string, string> = {
  'Computer Engineering': 'Bilgisayar Mühendisliği',
  'Artificial Intelligence Engineering': 'Yapay Zeka Mühendisliği',
};

function companyAbbr(name: string): string {
  const words = name.trim().split(/\s+/);
  if (words.length >= 2) return (words[0][0] + words[1][0]).toUpperCase();
  return name.slice(0, 2).toUpperCase();
}

type BadgeVariant = 'success' | 'warning' | 'danger';

function Badge({ label, variant }: { label: string; variant: BadgeVariant }) {
  const cls: Record<BadgeVariant, string> = {
    success: 'bg-success-subtle text-success border border-success-border',
    warning: 'bg-warning-subtle text-warning border border-warning-border',
    danger: 'bg-danger-subtle text-danger border border-danger-border',
  };
  return (
    <span className={`inline-block text-[10px] font-bold uppercase tracking-widest px-2 py-0.5 rounded-full ${cls[variant]}`}>
      {label}
    </span>
  );
}


export function CoordinatorStatisticsPage() {
  const { t } = useTranslation('statistics');
  const { t: tCompanies } = useTranslation('companies');
  const navigate = useNavigate();
  const [filter, setFilter] = useState<Partial<StatisticsFilter>>({});

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['coordinator-statistics', filter],
    queryFn: () => getInternshipStatistics(filter),
  });

  const { data: companiesData } = useQuery({
    queryKey: ['coordinator-companies'],
    queryFn: getCompanies,
  });

  const { data: sectors = [] } = useQuery({
    queryKey: ['company-sectors'],
    queryFn: getCompanySectors,
  });

  const sectorNameByCode = new Map(mergeDefaultCompanySectors(sectors).map((sector) => [sector.code, sector.name]));

  function sectorName(code: string) {
    return sectorNameByCode.get(code) ?? tCompanies(`sector.${code}`, { defaultValue: code });
  }

  const topCompanies = [...(companiesData ?? [])].sort((a, b) => b.internshipCount - a.internshipCount).slice(0, 4);

  const activeTotal = data ? data.total - data.draftCount : 0;

  const mandatoryCount = data ? data.courseCodeBreakdown.reduce((s, x) => s + x.count, 0) : 0;
  const voluntaryCount = data ? data.total - mandatoryCount : 0;

  const donutSlices = data
    ? (() => {
        const slices = data.courseCodeBreakdown.map((c, i) => ({
          label: c.courseCode,
          value: c.count,
          color: DONUT_COLORS[i % DONUT_COLORS.length],
        }));
        if (voluntaryCount > 0) {
          slices.push({
            label: t('section.voluntary'),
            value: voluntaryCount,
            color: DONUT_COLORS[slices.length % DONUT_COLORS.length],
          });
        }
        return slices;
      })()
    : [];

  const statusBars = (data?.statusBreakdown ?? [])
    .filter((s) => s.status !== 'DRAFT')
    .sort((a, b) => b.count - a.count)
    .map((s) => ({ label: t(`status.${s.status}`, { defaultValue: s.status }), count: s.count }));


  return (
    <div className="mx-auto max-w-7xl space-y-6 pb-16">

      {/* Header */}
      <header className="flex items-center justify-between gap-4 flex-wrap">
        <div className="flex gap-2 items-center flex-wrap">
          <button
            type="button"
            disabled={!data}
            onClick={() => data && exportStatisticsToPdf(data, companiesData ?? [])}
            className="flex items-center gap-1.5 rounded-control bg-primary px-4 py-2 text-body-sm font-semibold text-white hover:bg-primary/90 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            <FileDown size={14} />
            {t('exportPdf')}
          </button>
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
        <div className="rounded-card bg-card border border-border shadow-card p-12 text-center">
          <p className="text-body-sm text-text-muted">{t('loading')}</p>
        </div>
      )}

      {/* Error */}
      {isError && (
        <div className="rounded-card bg-danger-subtle border border-danger/20 p-6 flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">
            {(error as Error)?.message ?? t('error')}
          </p>
        </div>
      )}

      {/* Empty */}
      {!isLoading && !isError && data && data.total === 0 && (
        <div className="rounded-card bg-card border border-border shadow-card p-12 text-center space-y-2">
          <BarChart2 size={36} className="mx-auto text-text-muted" />
          <p className="text-body-sm text-text-muted">{t('empty')}</p>
        </div>
      )}

      {/* ── Content ────────────────────────────────────────── */}
      {data && data.total > 0 && (
        <>
          {/* Metric cards */}
          <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">

            {/* Overall Success Rate */}
            <div className="rounded-card bg-card border border-border shadow-card p-5 flex flex-col gap-3">
              <Badge
                label={data.approvalRate >= 70 ? t('badge.targetMet') : t('badge.needsReview')}
                variant={data.approvalRate >= 70 ? 'success' : 'warning'}
              />
              <div>
                <p className="text-caption text-text-muted uppercase tracking-wide mb-1">
                  {t('card.overallSuccessRate')}
                </p>
                <p className="text-3xl font-bold text-text-primary leading-none">
                  {data.approvalRate}%
                </p>
              </div>
            </div>

            {/* Late Submission Rate */}
            <div className="rounded-card bg-card border border-border shadow-card p-5 flex flex-col gap-3">
              <Badge
                label={data.lateSubmissionRate > 10 ? t('badge.needsReview') : t('badge.compliant')}
                variant={data.lateSubmissionRate > 10 ? 'warning' : 'success'}
              />
              <div>
                <p className="text-caption text-text-muted uppercase tracking-wide mb-1">
                  {t('card.lateSubmissionRate')}
                </p>
                <p className="text-3xl font-bold text-text-primary leading-none">
                  {data.lateSubmissionRate}%
                </p>
              </div>
            </div>

            {/* Total Active */}
            <div className="rounded-card bg-card border border-border shadow-card p-5 flex flex-col justify-between">
              <p className="text-caption text-text-muted uppercase tracking-wide">
                {t('card.totalActive')}
              </p>
              <div>
                <p className="text-3xl font-bold text-primary leading-none">{activeTotal}</p>
                <p className="text-caption text-text-muted mt-1">
                  {t('card.totalLabel')}: {data.total}
                </p>
              </div>
            </div>

            {/* Compliance Score */}
            <div className="rounded-card bg-card border border-border shadow-card p-5 flex flex-col gap-3">
              <Badge
                label={data.complianceScore >= 80 ? t('badge.compliant') : t('badge.needsReview')}
                variant={data.complianceScore >= 80 ? 'success' : 'warning'}
              />
              <div>
                <p className="text-caption text-text-muted uppercase tracking-wide mb-1">
                  {t('card.complianceScore')}
                </p>
                <p className="text-3xl font-bold text-text-primary leading-none">
                  {data.complianceScore}%
                </p>
              </div>
            </div>
          </div>

          {/* Charts row */}
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">

            {/* Status distribution */}
            <div className="rounded-card bg-card border border-border shadow-card p-6 space-y-5">
              <div>
                <h2 className="text-h3 text-text-primary">{t('section.statusBreakdown')}</h2>
              </div>
              <HorizontalBarChart items={statusBars} colorClass="bg-primary" />
            </div>

            {/* Donut — course distribution */}
            <div className="rounded-card bg-card border border-border shadow-card p-6 flex flex-col gap-5">
              <h2 className="text-h3 text-text-primary">{t('section.courseBreakdown')}</h2>
              <div className="flex-1 flex items-center">
                <DonutChart
                  slices={donutSlices}
                  centerValue={data.total}
                  centerLabel={t('section.internships')}
                />
              </div>

              {/* Mandatory vs Voluntary split */}
              <div className="border-t border-border pt-4 space-y-2">
                <div className="flex items-center justify-between text-caption text-text-muted mb-1">
                  <span>{t('section.mandatory')} <span className="font-semibold text-text-primary">{mandatoryCount}</span></span>
                  <span>{t('section.voluntary')} <span className="font-semibold text-text-primary">{voluntaryCount}</span></span>
                </div>
                <div className="h-2 rounded-full bg-border overflow-hidden flex">
                  {data.total > 0 && (
                    <>
                      <div
                        className="h-full transition-all duration-500"
                        style={{ width: `${(mandatoryCount / data.total) * 100}%`, background: DONUT_COLORS[0] }}
                      />
                      <div
                        className="h-full transition-all duration-500"
                        style={{ width: `${(voluntaryCount / data.total) * 100}%`, background: DONUT_COLORS[2] }}
                      />
                    </>
                  )}
                </div>
                <div className="flex items-center gap-4 text-caption text-text-muted">
                  <span className="flex items-center gap-1.5">
                    <span className="w-2 h-2 rounded-full inline-block" style={{ background: DONUT_COLORS[0] }} />
                    {t('section.mandatory')}
                  </span>
                  <span className="flex items-center gap-1.5">
                    <span className="w-2 h-2 rounded-full inline-block" style={{ background: DONUT_COLORS[2] }} />
                    {t('section.voluntary')}
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Lower row — real data */}
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">

            {/* Rule breakdown */}
            <div className="rounded-card bg-card border border-border shadow-card p-6 space-y-5">
              <div>
                <h2 className="text-h3 text-text-primary">{t('section.ruleBreakdown')}</h2>
              </div>
              {data.ruleBreakdown.length === 0 ? (
                <p className="text-body-sm text-text-muted text-center py-4">{t('section.noRuleData')}</p>
              ) : (
                <HorizontalBarChart
                  items={data.ruleBreakdown.map((r) => ({
                    label: t(`rule.${r.ruleCode}`, { defaultValue: r.ruleCode }),
                    count: r.count,
                  }))}
                  colorClass="bg-danger"
                />
              )}
            </div>

            {/* Department breakdown */}
            <div className="rounded-card bg-card border border-border shadow-card p-6 space-y-5">
              <div>
                <h2 className="text-h3 text-text-primary">{t('section.deptBreakdown')}</h2>
              </div>
              {data.departmentBreakdown.length === 0 ? (
                <p className="text-body-sm text-text-muted text-center py-4">{t('section.noDeptData')}</p>
              ) : (
                <HorizontalBarChart
                  items={data.departmentBreakdown.map((d) => ({
                    label: DEPT_LABELS[d.department] ?? d.department,
                    count: d.count,
                  }))}
                  colorClass="bg-primary"
                />
              )}
            </div>
          </div>

          {/* Top companies */}
          <div className="rounded-card bg-card border border-border shadow-card p-6">
            <div className="flex items-center justify-between mb-5">
              <div>
                <h2 className="text-h3 text-text-primary">{t('section.topCompanies')}</h2>
              </div>
              <button
                type="button"
                onClick={() => navigate('/coordinator/companies')}
                className="text-body-sm text-primary font-medium hover:underline transition-colors"
              >
                {t('section.viewAllPartners')}
              </button>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-body-sm">
                <thead>
                  <tr className="border-b border-border">
                    {(['table.company', 'table.sector', 'table.activeInterns'] as const).map((key) => (
                      <th key={key} className="text-left pb-2 pr-6 text-caption font-medium text-text-muted uppercase tracking-wide">
                        {t(key)}
                      </th>
                    ))}
                    <th className="pb-2" />
                  </tr>
                </thead>
                <tbody>
                  {topCompanies.map((co) => (
                    <tr key={co.id} className="border-b border-border/50 hover:bg-card-hover transition-colors">
                      <td className="py-3 pr-6">
                        <div className="flex items-center gap-3">
                          <span className="w-8 h-8 rounded-lg bg-primary-subtle text-primary text-caption font-bold flex items-center justify-center flex-shrink-0">
                            {companyAbbr(co.name)}
                          </span>
                          <span className="font-medium text-text-primary">{co.name}</span>
                        </div>
                      </td>
                      <td className="py-3 pr-6">
                        {co.sector ? (
                          <span className="text-caption px-2.5 py-0.5 rounded-full bg-primary-subtle text-primary font-semibold">
                            {sectorName(co.sector)}
                          </span>
                        ) : (
                          <span className="text-text-muted">—</span>
                        )}
                      </td>
                      <td className="py-3 pr-6 font-medium text-text-primary">{co.internshipCount}</td>
                      <td className="py-3">
                        <button
                          type="button"
                          onClick={() => navigate(`/coordinator/companies/${co.id}`, { state: { companyName: co.name } })}
                          className="text-primary hover:opacity-70 transition-opacity text-base"
                        >
                          ↗
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
