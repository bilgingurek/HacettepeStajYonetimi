import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { StatisticsFilter } from '../types';

interface StatisticsFilterBarProps {
  onApply: (filter: Partial<StatisticsFilter>) => void;
}

const SEMESTER_OPTIONS = [
  { key: 'all', value: '' },
  { key: 'period1', value: '1' },
  { key: 'period2', value: '2' },
];

const DEPT_OPTIONS = [
  { key: 'allDepts', value: '' },
  { key: 'aiEng', value: 'AI' },
  { key: 'computerEng', value: 'CS' },
];

export function StatisticsFilterBar({ onApply }: StatisticsFilterBarProps) {
  const { t } = useTranslation('statistics');
  const [periodId, setPeriodId] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [department, setDepartment] = useState('');

  const dateError = startDate && endDate && startDate > endDate
    ? t('filter.dateRangeError')
    : null;

  function handleApply() {
    if (dateError) return;
    onApply({
      academicPeriodId: periodId || undefined,
      startDate: startDate || undefined,
      endDate: endDate || undefined,
    });
  }

  function handleReset() {
    setPeriodId('');
    setStartDate('');
    setEndDate('');
    setDepartment('');
    onApply({});
  }

  return (
    <div className="rounded-card bg-card border border-border shadow-card p-4">
      <div className="flex flex-wrap items-end gap-4">

        {/* Semester */}
        <div className="flex flex-col gap-1 min-w-[160px]">
          <label className="text-caption font-medium text-text-muted uppercase tracking-wide">
            {t('filter.semester')}
          </label>
          <select
            value={periodId}
            onChange={(e) => setPeriodId(e.target.value)}
            className="rounded-control border border-border bg-surface px-3 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary"
          >
            {SEMESTER_OPTIONS.map((o) => (
              <option key={o.value} value={o.value}>
                {t(`filter.semesterOptions.${o.key}`)}
              </option>
            ))}
          </select>
        </div>

        {/* Date Range */}
        <div className="flex flex-col gap-1">
          <label className="text-caption font-medium text-text-muted uppercase tracking-wide">
            {t('filter.dateRange')}
          </label>
          <div className="flex items-center gap-2">
            <input
              type="date"
              value={startDate}
              max={endDate || undefined}
              onChange={(e) => setStartDate(e.target.value)}
              className={`rounded-control border bg-surface px-3 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary ${dateError ? 'border-danger' : 'border-border'}`}
            />
            <span className="text-text-muted">—</span>
            <input
              type="date"
              value={endDate}
              min={startDate || undefined}
              onChange={(e) => setEndDate(e.target.value)}
              className={`rounded-control border bg-surface px-3 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary ${dateError ? 'border-danger' : 'border-border'}`}
            />
          </div>
          {dateError && <p className="text-caption text-danger mt-0.5">{dateError}</p>}
        </div>

        {/* Department */}
        <div className="flex flex-col gap-1 min-w-[180px]">
          <label className="text-caption font-medium text-text-muted uppercase tracking-wide">
            {t('filter.department')}
          </label>
          <select
            value={department}
            onChange={(e) => setDepartment(e.target.value)}
            className="rounded-control border border-border bg-surface px-3 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary"
          >
            {DEPT_OPTIONS.map((o) => (
              <option key={o.value} value={o.value}>
                {t(`filter.deptOptions.${o.key}`)}
              </option>
            ))}
          </select>
        </div>

        {/* Actions */}
        <div className="flex gap-2">
          <button
            type="button"
            onClick={handleApply}
            disabled={!!dateError}
            className="rounded-control bg-primary px-5 py-2 text-body-sm font-semibold text-white hover:bg-primary/90 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            {t('applyFilters')}
          </button>
          <button
            type="button"
            onClick={handleReset}
            className="rounded-control border border-border px-4 py-2 text-body-sm font-semibold text-text-secondary hover:bg-card transition-colors"
          >
            {t('resetFilters')}
          </button>
        </div>

      </div>
    </div>
  );
}
