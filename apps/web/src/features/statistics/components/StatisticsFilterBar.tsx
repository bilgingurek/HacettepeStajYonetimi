import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { StatisticsFilter } from '../types';

interface StatisticsFilterBarProps {
  onApply: (filter: Partial<StatisticsFilter>) => void;
}

export function StatisticsFilterBar({ onApply }: StatisticsFilterBarProps) {
  const { t } = useTranslation('statistics');
  const [periodId, setPeriodId] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');

  function handleApply() {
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
    onApply({});
  }

  return (
    <div className="rounded-card bg-card border border-border shadow-card p-4 flex flex-wrap items-end gap-4">
      <div className="flex flex-col gap-1 min-w-[140px]">
        <label className="text-caption text-text-muted">{t('filter.semester')}</label>
        <input
          type="number"
          min={1}
          value={periodId}
          onChange={(e) => setPeriodId(e.target.value)}
          placeholder={t('filter.semesterPlaceholder')}
          className="rounded-control border border-border bg-surface px-3 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary"
        />
      </div>

      <div className="flex flex-col gap-1 min-w-[150px]">
        <label className="text-caption text-text-muted">{t('filter.startDate')}</label>
        <input
          type="date"
          value={startDate}
          onChange={(e) => setStartDate(e.target.value)}
          className="rounded-control border border-border bg-surface px-3 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary"
        />
      </div>

      <div className="flex flex-col gap-1 min-w-[150px]">
        <label className="text-caption text-text-muted">{t('filter.endDate')}</label>
        <input
          type="date"
          value={endDate}
          onChange={(e) => setEndDate(e.target.value)}
          className="rounded-control border border-border bg-surface px-3 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary"
        />
      </div>

      <div className="flex gap-2 pb-0.5">
        <button
          type="button"
          onClick={handleApply}
          className="rounded-control bg-primary px-4 py-2 text-body-sm font-semibold text-white hover:bg-primary/90 transition-colors"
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
  );
}
