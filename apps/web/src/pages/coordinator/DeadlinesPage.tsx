import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { CalendarDays, Plus, CheckCircle2, Clock } from 'lucide-react';
import { getAllPeriods } from '../../services/internshipPeriod';
import type { InternshipPeriod } from '../../types/internship';
import { CreatePeriodForm } from './components/CreatePeriodForm';
import { PeriodCard } from './components/PeriodCard';

function daysUntil(iso: string): number {
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}

export function DeadlinesPage() {
  const { t } = useTranslation('deadlines');
  const [periods, setPeriods] = useState<InternshipPeriod[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getAllPeriods()
      .then(setPeriods)
      .catch(() => setError(t('error')))
      .finally(() => setLoading(false));
  }, [t]);

  function handleCreated(period: InternshipPeriod) {
    setPeriods((prev) => [period, ...prev]);
    setShowCreate(false);
  }

  function handleUpdated(updated: InternshipPeriod) {
    setPeriods((prev) => prev.map((p) => (p.id === updated.id ? updated : p)));
  }

  const activePeriods = periods.filter((p) => p.isActive);
  const inactivePeriods = periods.filter((p) => !p.isActive);

  return (
    <div className="space-y-6">

      {/* Breadcrumb */}
      <nav className="flex items-center gap-1.5 text-xs text-text-muted">
        <Link to="/coordinator/dashboard" className="transition-colors hover:text-text-primary">
          {t('breadcrumb.dashboard')}
        </Link>
        <span className="text-border-strong">›</span>
        <span className="font-medium text-text-primary">{t('breadcrumb.deadlines')}</span>
      </nav>

      {/* Header */}
      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-h1 font-bold text-text-primary">{t('title')}</h1>
          <p className="mt-1 text-body-sm text-text-muted">
            {t('subtitle')}
          </p>
        </div>
        <button
          type="button"
          onClick={() => setShowCreate(!showCreate)}
          className="flex items-center gap-2 rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-primary/90"
        >
          <Plus size={16} />
          {t('actions.newPeriod')}
        </button>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-3 gap-4">
        <div className="rounded-xl border border-border bg-card p-4 shadow-sm">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-primary/10">
            <CalendarDays size={18} className="text-primary" />
          </div>
          <p className="mt-3 text-xs font-medium uppercase tracking-wide text-text-muted">{t('stats.totalPeriods')}</p>
          <p className="mt-0.5 text-2xl font-bold text-text-primary">{periods.length}</p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4 shadow-sm">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-green-100">
            <CheckCircle2 size={18} className="text-green-600" />
          </div>
          <p className="mt-3 text-xs font-medium uppercase tracking-wide text-text-muted">{t('stats.activePeriods')}</p>
          <p className="mt-0.5 text-2xl font-bold text-text-primary">{activePeriods.length}</p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4 shadow-sm">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-amber-50">
            <Clock size={18} className="text-amber-600" />
          </div>
          <p className="mt-3 text-xs font-medium uppercase tracking-wide text-text-muted">{t('stats.upcomingDeadlines')}</p>
          <p className="mt-0.5 text-2xl font-bold text-text-primary">
            {activePeriods.filter((p) => daysUntil(p.submissionDeadline) >= 0).length}
          </p>
        </div>
      </div>

      {/* Create Form */}
      {showCreate && (
        <div className="rounded-xl border border-primary/20 bg-card p-6 shadow-sm">
          <h2 className="mb-4 text-sm font-semibold text-text-primary">{t('createForm.title')}</h2>
          <CreatePeriodForm
            onCreated={handleCreated}
            onCancel={() => setShowCreate(false)}
          />
        </div>
      )}

      {/* Error */}
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {error}
        </div>
      )}

      {/* Loading */}
      {loading && (
        <div className="flex items-center justify-center py-12 text-sm text-text-muted">
          {t('loading')}
        </div>
      )}

      {/* Active Periods */}
      {!loading && activePeriods.length > 0 && (
        <section className="space-y-3">
          <h2 className="text-sm font-semibold uppercase tracking-wider text-text-muted">{t('sections.activePeriods')}</h2>
          {activePeriods.map((p) => (
            <PeriodCard
              key={p.id}
              period={p}
              onUpdated={handleUpdated}
              onDeactivated={handleUpdated}
            />
          ))}
        </section>
      )}

      {/* Inactive Periods */}
      {!loading && inactivePeriods.length > 0 && (
        <section className="space-y-3">
          <h2 className="text-sm font-semibold uppercase tracking-wider text-text-muted">{t('sections.pastPeriods')}</h2>
          {inactivePeriods.map((p) => (
            <PeriodCard
              key={p.id}
              period={p}
              onUpdated={handleUpdated}
              onDeactivated={handleUpdated}
            />
          ))}
        </section>
      )}

      {/* Empty state */}
      {!loading && periods.length === 0 && !error && (
        <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-border py-16 text-center">
          <CalendarDays size={36} className="text-text-muted" />
          <p className="mt-3 text-sm font-medium text-text-primary">{t('empty.title')}</p>
          <p className="mt-1 text-xs text-text-muted">{t('empty.subtitle')}</p>
        </div>
      )}
    </div>
  );
}
