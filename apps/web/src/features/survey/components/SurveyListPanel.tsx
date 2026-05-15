import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ClipboardList, Search, Plus } from 'lucide-react';
import type { SurveySummary } from '../types/survey';

interface SurveyListPanelProps {
  surveys: SurveySummary[];
  selectedId: number | null;
  onSelect: (id: number) => void;
  onNew: () => void;
}

export function SurveyListPanel({ surveys, selectedId, onSelect, onNew }: SurveyListPanelProps) {
  const { t } = useTranslation('survey');
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<'all' | 'active' | 'inactive'>('all');

  const filtered = surveys.filter(s => {
    const matchSearch = s.title.toLowerCase().includes(search.toLowerCase());
    const matchStatus =
      statusFilter === 'all' ||
      (statusFilter === 'active' ? s.active : !s.active);
    return matchSearch && matchStatus;
  });

  return (
    <div className="flex flex-col h-full">
      {/* Panel header */}
      <div className="px-4 py-3 border-b border-border space-y-2.5">
        <div>
          <button
            type="button"
            onClick={onNew}
            className="flex h-9 w-full items-center justify-center gap-1 rounded-control bg-primary px-3 text-xs font-semibold text-primary-fg transition-colors hover:bg-primary-hover"
          >
            <Plus size={11} />
            {t('admin.createSurvey')}
          </button>
        </div>

        {/* Search */}
        <div className="relative">
          <Search
            size={13}
            className="absolute left-2.5 top-1/2 -translate-y-1/2 text-text-muted pointer-events-none"
          />
          <input
            type="text"
            value={search}
            onChange={e => setSearch(e.target.value)}
            placeholder={t('admin.search.placeholder')}
            className="w-full h-8 pl-8 pr-3 rounded-control border border-border bg-surface text-text-primary text-xs focus:outline-none focus:border-primary focus:shadow-focus transition-colors"
          />
        </div>

        {/* Status filter pills */}
        <div className="flex gap-1">
          {(['all', 'active', 'inactive'] as const).map(f => (
            <button
              key={f}
              type="button"
              onClick={() => setStatusFilter(f)}
              className={[
                'px-2.5 py-0.5 rounded-full text-xs font-medium transition-colors',
                statusFilter === f
                  ? 'bg-primary text-primary-fg'
                  : 'text-text-muted hover:text-text-secondary hover:bg-surface-subtle',
              ].join(' ')}
            >
              {f === 'all'
                ? t('admin.search.filterAll')
                : f === 'active'
                ? t('admin.status.published')
                : t('admin.status.draft')}
            </button>
          ))}
        </div>
      </div>

      {/* Survey items */}
      <div className="flex-1 overflow-y-auto divide-y divide-border">
        {filtered.length === 0 ? (
          <div className="flex flex-col items-center justify-center py-10 px-4 text-center">
            <ClipboardList size={28} className="text-text-muted mb-2 opacity-40" />
            <p className="text-xs text-text-muted">{t('admin.noSurveys')}</p>
          </div>
        ) : (
          filtered.map(s => (
            <button
              key={s.id}
              type="button"
              onClick={() => onSelect(s.id)}
              className={[
                'w-full text-left px-4 py-3 transition-colors border-l-2',
                selectedId === s.id
                  ? 'bg-primary-subtle/40 border-l-primary'
                  : 'border-l-transparent hover:bg-surface-subtle',
              ].join(' ')}
            >
              <div className="flex items-start justify-between gap-2">
                <div className="min-w-0 flex-1">
                  <p
                    className={[
                      'text-xs font-semibold truncate',
                      selectedId === s.id ? 'text-primary' : 'text-text-primary',
                    ].join(' ')}
                  >
                    {s.title}
                  </p>
                  <p className="text-xs text-text-muted mt-0.5">
                    {t('admin.table.period')} #{s.academicPeriodId}
                  </p>
                </div>
                <div className="shrink-0 flex flex-col items-end gap-1">
                  <span
                    className={[
                      'text-xs px-2 py-0.5 rounded-full font-medium',
                      s.active
                        ? 'bg-success-subtle text-success-fg'
                        : 'bg-surface-subtle text-text-muted border border-border',
                    ].join(' ')}
                  >
                    {s.active ? t('admin.status.published') : t('admin.status.draft')}
                  </span>
                  <span className="text-xs text-text-muted">
                    {s.submissionCount} {t('admin.table.submissions')}
                  </span>
                </div>
              </div>
            </button>
          ))
        )}
      </div>
    </div>
  );
}
