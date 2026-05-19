import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  CalendarDays,
  PencilLine,
  PowerOff,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  Trash2,
} from 'lucide-react';
import { deactivatePeriod, deletePeriod } from '../../../services/internshipPeriod';
import type { InternshipPeriod } from '../../../types/internship';
import { EditDeadlineForm } from './EditDeadlineForm';

export interface PeriodCardProps {
  period: InternshipPeriod;
  onUpdated: (p: InternshipPeriod) => void;
  onDeactivated: (p: InternshipPeriod) => void;
  onDeleted: (id: number) => void;
}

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

export function PeriodCard({ period, onUpdated, onDeactivated, onDeleted }: PeriodCardProps) {
  const { t } = useTranslation('deadlines');
  const [editing, setEditing] = useState(false);
  const [deactivating, setDeactivating] = useState(false);
  const [deleting, setDeleting] = useState(false);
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

  async function handleDelete() {
    if (!window.confirm(t('card.deleteConfirm'))) {
      return;
    }
    setDeleting(true);
    try {
      await deletePeriod(period.id);
      onDeleted(period.id);
    } finally {
      setDeleting(false);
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

      <div className="mt-4 flex items-center gap-2 border-t border-border pt-3">
        {period.isActive && (
          <>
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
          </>
        )}

        <button
          type="button"
          onClick={() => void handleDelete()}
          disabled={deleting}
          className="flex items-center gap-1.5 rounded-lg border border-red-200 px-3 py-1.5 text-xs font-medium text-red-600 transition-colors hover:bg-red-50 disabled:opacity-60"
        >
          <Trash2 size={13} />
          {deleting ? t('card.deleting') : t('card.delete')}
        </button>

        <p className="ml-auto text-xs text-text-muted">
          {t('card.createdBy', { name: period.createdByFullName })}
        </p>
      </div>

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
