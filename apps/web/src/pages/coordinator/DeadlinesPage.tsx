import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
  CalendarDays,
  Plus,
  PencilLine,
  PowerOff,
  CheckCircle2,
  Clock,
  ChevronDown,
  ChevronUp,
} from 'lucide-react';
import {
  getAllPeriods,
  createPeriod,
  updateDeadline,
  deactivatePeriod,
} from '../../services/internshipPeriod';
import type {
  InternshipPeriod,
  InternshipSemester,
  CreateInternshipPeriodRequest,
  UpdateDeadlineRequest,
} from '../../types/internship';

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

function formatDate(iso: string) {
  return new Date(iso).toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
}

function daysUntil(iso: string): number {
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}

// ---------------------------------------------------------------------------
// Create Period Form
// ---------------------------------------------------------------------------

interface CreateFormProps {
  onCreated: (p: InternshipPeriod) => void;
  onCancel: () => void;
}

function CreatePeriodForm({ onCreated, onCancel }: CreateFormProps) {
  const { t } = useTranslation('deadlines');
  const [form, setForm] = useState<CreateInternshipPeriodRequest>({
    academicYear: '',
    semester: 'SPRING',
    submissionStartDate: '',
    submissionDeadline: '',
    description: '',
  });
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const created = await createPeriod(form);
      onCreated(created);
    } catch (err) {
      setError(err instanceof Error ? err.message : t('createForm.error'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {error}
        </div>
      )}

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.academicYear.label')} <span className="text-red-500">*</span>
          </label>
          <input
            type="text"
            placeholder={t('createForm.academicYear.placeholder')}
            value={form.academicYear}
            onChange={(e) => setForm({ ...form, academicYear: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary placeholder:text-text-muted focus:border-primary focus:outline-none"
          />
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.semester.label')} <span className="text-red-500">*</span>
          </label>
          <select
            value={form.semester}
            onChange={(e) => setForm({ ...form, semester: e.target.value as InternshipSemester })}
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary focus:border-primary focus:outline-none"
          >
            <option value="FALL">{t('semesters.FALL')}</option>
            <option value="SPRING">{t('semesters.SPRING')}</option>
            <option value="SUMMER">{t('semesters.SUMMER')}</option>
          </select>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.submissionOpens.label')} <span className="text-red-500">*</span>
          </label>
          <input
            type="date"
            value={form.submissionStartDate}
            onChange={(e) => setForm({ ...form, submissionStartDate: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary focus:border-primary focus:outline-none"
          />
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.submissionDeadline.label')} <span className="text-red-500">*</span>
          </label>
          <input
            type="date"
            value={form.submissionDeadline}
            onChange={(e) => setForm({ ...form, submissionDeadline: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary focus:border-primary focus:outline-none"
          />
        </div>
      </div>

      <div>
        <label className="mb-1 block text-xs font-medium text-text-secondary">
          {t('createForm.description.label')}
        </label>
        <textarea
          rows={2}
          placeholder={t('createForm.description.placeholder')}
          value={form.description ?? ''}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
          className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary placeholder:text-text-muted focus:border-primary focus:outline-none"
        />
      </div>

      <div className="flex items-center justify-end gap-3">
        <button
          type="button"
          onClick={onCancel}
          className="rounded-lg border border-border px-4 py-2 text-sm font-medium text-text-secondary transition-colors hover:bg-surface"
        >
          {t('createForm.cancel')}
        </button>
        <button
          type="submit"
          disabled={loading}
          className="flex items-center gap-2 rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-primary/90 disabled:opacity-60"
        >
          {loading ? t('createForm.submitting') : t('createForm.submit')}
        </button>
      </div>
    </form>
  );
}

// ---------------------------------------------------------------------------
// Edit Deadline Form (inline)
// ---------------------------------------------------------------------------

interface EditFormProps {
  period: InternshipPeriod;
  onUpdated: (p: InternshipPeriod) => void;
  onCancel: () => void;
}

function EditDeadlineForm({ period, onUpdated, onCancel }: EditFormProps) {
  const { t } = useTranslation('deadlines');
  const [form, setForm] = useState<UpdateDeadlineRequest>({
    submissionStartDate: period.submissionStartDate,
    submissionDeadline: period.submissionDeadline,
    description: period.description ?? '',
  });
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const updated = await updateDeadline(period.id, form);
      onUpdated(updated);
    } catch (err) {
      setError(err instanceof Error ? err.message : t('editForm.error'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="mt-3 space-y-3 rounded-lg border border-border bg-surface p-4">
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-xs text-red-700">
          {error}
        </div>
      )}
      <div className="grid grid-cols-2 gap-3">
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('editForm.submissionOpens')}
          </label>
          <input
            type="date"
            value={form.submissionStartDate}
            onChange={(e) => setForm({ ...form, submissionStartDate: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-card px-3 py-1.5 text-sm focus:border-primary focus:outline-none"
          />
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('editForm.submissionDeadline')}
          </label>
          <input
            type="date"
            value={form.submissionDeadline}
            onChange={(e) => setForm({ ...form, submissionDeadline: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-card px-3 py-1.5 text-sm focus:border-primary focus:outline-none"
          />
        </div>
      </div>
      <div>
        <label className="mb-1 block text-xs font-medium text-text-secondary">
          {t('editForm.description')}
        </label>
        <input
          type="text"
          value={form.description ?? ''}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
          className="w-full rounded-lg border border-border bg-card px-3 py-1.5 text-sm focus:border-primary focus:outline-none"
        />
      </div>
      <div className="flex justify-end gap-2">
        <button
          type="button"
          onClick={onCancel}
          className="rounded-lg border border-border px-3 py-1.5 text-xs font-medium text-text-secondary hover:bg-card"
        >
          {t('editForm.cancel')}
        </button>
        <button
          type="submit"
          disabled={loading}
          className="rounded-lg bg-primary px-3 py-1.5 text-xs font-medium text-white hover:bg-primary/90 disabled:opacity-60"
        >
          {loading ? t('editForm.submitting') : t('editForm.submit')}
        </button>
      </div>
    </form>
  );
}

// ---------------------------------------------------------------------------
// Period Card
// ---------------------------------------------------------------------------

interface PeriodCardProps {
  period: InternshipPeriod;
  onUpdated: (p: InternshipPeriod) => void;
  onDeactivated: (p: InternshipPeriod) => void;
}

function PeriodCard({ period, onUpdated, onDeactivated }: PeriodCardProps) {
  const { t } = useTranslation('deadlines');
  const [editing, setEditing] = useState(false);
  const [deactivating, setDeactivating] = useState(false);
  const days = daysUntil(period.submissionDeadline);
  const isPast = days < 0;

  async function handleDeactivate() {
    setDeactivating(true);
    try {
      const updated = await deactivatePeriod(period.id);
      onDeactivated(updated);
    } finally {
      setDeactivating(false);
    }
  }

  return (
    <div className={`rounded-xl border bg-card p-5 shadow-sm transition-all ${period.isActive ? 'border-border' : 'border-border opacity-60'}`}>
      <div className="flex items-start justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-xl ${period.isActive ? 'bg-primary/10' : 'bg-surface'}`}>
            <CalendarDays size={20} className={period.isActive ? 'text-primary' : 'text-text-muted'} />
          </div>
          <div>
            <h3 className="text-sm font-semibold text-text-primary">
              {period.academicYear} — {t(`semesters.${period.semester}`)}
            </h3>
            {period.description && (
              <p className="mt-0.5 text-xs text-text-muted">{period.description}</p>
            )}
          </div>
        </div>

        <div className="flex shrink-0 items-center gap-2">
          {period.isActive ? (
            <span className="inline-flex items-center gap-1 rounded-full bg-green-50 px-2.5 py-0.5 text-xs font-medium text-green-700">
              <CheckCircle2 size={11} />
              {t('card.active')}
            </span>
          ) : (
            <span className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-500">
              {t('card.inactive')}
            </span>
          )}
        </div>
      </div>

      <div className="mt-4 grid grid-cols-3 gap-3">
        <div className="rounded-lg bg-surface px-3 py-2">
          <p className="text-xs text-text-muted">{t('card.opens')}</p>
          <p className="mt-0.5 text-sm font-medium text-text-primary">{formatDate(period.submissionStartDate)}</p>
        </div>
        <div className="rounded-lg bg-surface px-3 py-2">
          <p className="text-xs text-text-muted">{t('card.deadline')}</p>
          <p className="mt-0.5 text-sm font-medium text-text-primary">{formatDate(period.submissionDeadline)}</p>
        </div>
        <div className={`rounded-lg px-3 py-2 ${isPast ? 'bg-slate-50' : days <= 14 ? 'bg-red-50' : 'bg-amber-50'}`}>
          <p className="text-xs text-text-muted">{t('card.timeLeft')}</p>
          <p className={`mt-0.5 text-sm font-semibold ${isPast ? 'text-slate-400' : days <= 14 ? 'text-red-600' : 'text-amber-600'}`}>
            {isPast ? t('card.expired') : t('card.daysLeft', { days })}
          </p>
        </div>
      </div>

      {period.isActive && (
        <div className="mt-4 flex items-center gap-2 border-t border-border pt-3">
          <button
            type="button"
            onClick={() => setEditing(!editing)}
            className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-surface"
          >
            <PencilLine size={13} />
            {editing ? t('card.cancelEdit') : t('card.editDeadline')}
            {editing ? <ChevronUp size={13} /> : <ChevronDown size={13} />}
          </button>
          <button
            type="button"
            onClick={handleDeactivate}
            disabled={deactivating}
            className="flex items-center gap-1.5 rounded-lg border border-red-200 px-3 py-1.5 text-xs font-medium text-red-600 transition-colors hover:bg-red-50 disabled:opacity-60"
          >
            <PowerOff size={13} />
            {deactivating ? t('card.deactivating') : t('card.deactivate')}
          </button>
          <p className="ml-auto text-xs text-text-muted">
            {t('card.createdBy', { name: period.createdByFullName })}
          </p>
        </div>
      )}

      {editing && (
        <EditDeadlineForm
          period={period}
          onUpdated={(p) => { onUpdated(p); setEditing(false); }}
          onCancel={() => setEditing(false)}
        />
      )}
    </div>
  );
}

// ---------------------------------------------------------------------------
// Main Page
// ---------------------------------------------------------------------------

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
