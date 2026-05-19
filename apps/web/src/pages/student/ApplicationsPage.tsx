import { useState, useEffect } from 'react';
import {
  FileText,
  Clock,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Hourglass,
  BadgeCheck,
  RotateCcw,
  Ban,
  Send,
  CalendarDays,
} from 'lucide-react';
import { getMyApplications } from '../../services/internshipApplication';
import { getActivePeriods } from '../../services/internshipPeriod';
import type { InternshipApplication, InternshipStatus, InternshipPeriod } from '../../types/internship';

// ---------------------------------------------------------------------------
// Status configuration
// ---------------------------------------------------------------------------

interface StatusConfig {
  label: string;
  icon: React.ReactNode;
  bg: string;
  text: string;
  border: string;
  step: number;
}

const STATUS_CONFIG: Record<InternshipStatus, StatusConfig> = {
  DRAFT: {
    label: 'Draft',
    icon: <FileText size={13} />,
    bg: 'bg-slate-100', text: 'text-slate-600', border: 'border-slate-200', step: 0,
  },
  SUBMITTED: {
    label: 'Submitted',
    icon: <Send size={13} />,
    bg: 'bg-sky-50', text: 'text-sky-700', border: 'border-sky-200', step: 1,
  },
  RULE_CHECK_FAILED: {
    label: 'Rule Check Failed',
    icon: <AlertTriangle size={13} />,
    bg: 'bg-orange-50', text: 'text-orange-700', border: 'border-orange-200', step: 1,
  },
  WAITING_COMPANY_CONFIRMATION: {
    label: 'Awaiting Company',
    icon: <Hourglass size={13} />,
    bg: 'bg-purple-50', text: 'text-purple-700', border: 'border-purple-200', step: 2,
  },
  WAITING_DOCUMENTS: {
    label: 'Waiting Documents',
    icon: <FileText size={13} />,
    bg: 'bg-amber-50', text: 'text-amber-700', border: 'border-amber-200', step: 2,
  },
  UNDER_REVIEW: {
    label: 'Under Review',
    icon: <Clock size={13} />,
    bg: 'bg-indigo-50', text: 'text-indigo-700', border: 'border-indigo-200', step: 3,
  },
  REVISION_REQUIRED: {
    label: 'Revision Required',
    icon: <RotateCcw size={13} />,
    bg: 'bg-orange-50', text: 'text-orange-700', border: 'border-orange-200', step: 3,
  },
  APPROVED: {
    label: 'Approved',
    icon: <BadgeCheck size={13} />,
    bg: 'bg-green-50', text: 'text-green-700', border: 'border-green-200', step: 4,
  },
  REJECTED: {
    label: 'Rejected',
    icon: <XCircle size={13} />,
    bg: 'bg-red-50', text: 'text-red-700', border: 'border-red-200', step: 4,
  },
  INVALIDATED: {
    label: 'Invalidated',
    icon: <Ban size={13} />,
    bg: 'bg-slate-100', text: 'text-slate-500', border: 'border-slate-200', step: 4,
  },
  COMPLETED: {
    label: 'Completed',
    icon: <CheckCircle2 size={13} />,
    bg: 'bg-emerald-50', text: 'text-emerald-700', border: 'border-emerald-200', step: 5,
  },
};

const PROGRESS_STEPS = ['Draft', 'Submitted', 'In Progress', 'Review', 'Decision', 'Done'];

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

function formatDate(iso: string | null) {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString('en-GB', {
    day: 'numeric', month: 'short', year: 'numeric',
  });
}

function daysUntil(iso: string | null): number | null {
  if (!iso) return null;
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}

// ---------------------------------------------------------------------------
// Status Badge
// ---------------------------------------------------------------------------

function StatusBadge({ status }: { status: InternshipStatus }) {
  const cfg = STATUS_CONFIG[status];
  return (
    <span className={`inline-flex items-center gap-1 rounded-full border px-2.5 py-0.5 text-xs font-medium ${cfg.bg} ${cfg.text} ${cfg.border}`}>
      {cfg.icon}
      {cfg.label}
    </span>
  );
}

// ---------------------------------------------------------------------------
// Progress Bar
// ---------------------------------------------------------------------------

function ProgressBar({ status }: { status: InternshipStatus }) {
  const cfg = STATUS_CONFIG[status];
  const step = cfg.step;
  const total = PROGRESS_STEPS.length - 1;
  const pct = Math.round((step / total) * 100);
  const isRejected = ['REJECTED', 'INVALIDATED', 'RULE_CHECK_FAILED'].includes(status);
  const fillColor = isRejected ? 'bg-red-400' : 'bg-primary';

  return (
    <div className="mt-3">
      <div className="flex items-center justify-between text-xs text-text-muted mb-1">
        <span className={isRejected ? 'text-red-600 font-medium' : 'text-text-secondary font-medium'}>
          {cfg.label}
        </span>
        <span>{pct}%</span>
      </div>
      <div
        className="h-1.5 w-full rounded-full bg-surface"
        role="progressbar"
        aria-label={`Internship status: ${cfg.label}`}
        aria-valuenow={pct}
        aria-valuemin={0}
        aria-valuemax={100}
      >
        <div
          className={`h-1.5 rounded-full transition-all ${fillColor}`}
          style={{ width: `${pct}%` }}
        />
      </div>
      <div className="mt-2 flex justify-between">
        {PROGRESS_STEPS.map((label, i) => {
          const reached = i <= step;
          const isCurrent = i === step;
          const dotColor = reached
            ? isRejected && isCurrent
              ? 'bg-red-400 ring-2 ring-red-200'
              : isCurrent
                ? 'bg-primary ring-2 ring-primary-subtle'
                : 'bg-primary'
            : 'bg-border';
          const dotSize = isCurrent ? 'h-2 w-2' : 'h-1.5 w-1.5';
          const textColor = reached
            ? isRejected && isCurrent
              ? 'text-red-500'
              : 'text-primary'
            : 'text-text-muted';
          return (
            <div
              key={label}
              className={`flex flex-col items-center gap-0.5 ${textColor}`}
              aria-current={isCurrent ? 'step' : undefined}
            >
              <div className={`${dotSize} rounded-full transition-all ${dotColor}`} />
              <span className="text-[10px] hidden sm:block">{label}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

// ---------------------------------------------------------------------------
// Application Card
// ---------------------------------------------------------------------------

function ApplicationCard({ app }: { app: InternshipApplication }) {
  const days = daysUntil(app.submissionDeadline);
  const isExpired = days !== null && days < 0;

  return (
    <div className="rounded-xl border border-border bg-card p-5 shadow-sm">
      <div className="flex items-start justify-between gap-4">
        <div>
          <h3 className="text-sm font-semibold text-text-primary">
            {app.title ?? `${app.internshipType} Internship`}
          </h3>
          <div className="mt-1 flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-text-muted">
            {app.courseCode && <span className="font-mono">{app.courseCode}</span>}
            {app.periodLabel && (
              <span className="flex items-center gap-1">
                <CalendarDays size={11} />
                {app.periodLabel}
              </span>
            )}
            <span>Application #{app.id}</span>
          </div>
        </div>
        <StatusBadge status={app.currentStatus} />
      </div>

      <ProgressBar status={app.currentStatus} />

      <div className="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-4">
        <div className="rounded-lg bg-surface px-3 py-2">
          <p className="text-xs text-text-muted">Start Date</p>
          <p className="mt-0.5 text-sm font-medium text-text-primary">{formatDate(app.startDate)}</p>
        </div>
        <div className="rounded-lg bg-surface px-3 py-2">
          <p className="text-xs text-text-muted">End Date</p>
          <p className="mt-0.5 text-sm font-medium text-text-primary">{formatDate(app.endDate)}</p>
        </div>
        <div className="rounded-lg bg-surface px-3 py-2">
          <p className="text-xs text-text-muted">Working Days</p>
          <p className="mt-0.5 text-sm font-medium text-text-primary">{app.workingDays ?? '—'}</p>
        </div>
        <div className={`rounded-lg px-3 py-2 ${isExpired ? 'bg-slate-50' : days !== null && days <= 7 ? 'bg-red-50' : 'bg-amber-50'}`}>
          <p className="text-xs text-text-muted">Deadline</p>
          <p className={`mt-0.5 text-sm font-semibold ${isExpired ? 'text-slate-400' : days !== null && days <= 7 ? 'text-red-600' : 'text-amber-600'}`}>
            {app.submissionDeadline
              ? isExpired
                ? `Expired ${formatDate(app.submissionDeadline)}`
                : days === 0
                  ? 'Today!'
                  : `${days}d left`
              : '—'}
          </p>
        </div>
      </div>

      <p className="mt-3 text-xs text-text-muted">
        Submitted on {formatDate(app.createdAt)} · Last updated {formatDate(app.updatedAt)}
      </p>
    </div>
  );
}

// ---------------------------------------------------------------------------
// Active Period Banner
// ---------------------------------------------------------------------------

function ActivePeriodBanner({ period }: { period: InternshipPeriod }) {
  const days = daysUntil(period.submissionDeadline);
  const isExpired = days !== null && days < 0;

  return (
    <div className={`rounded-xl border p-4 ${isExpired ? 'border-slate-200 bg-slate-50' : 'border-primary/20 bg-primary/5'}`}>
      <div className="flex items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className={`flex h-9 w-9 items-center justify-center rounded-xl ${isExpired ? 'bg-slate-200' : 'bg-primary/10'}`}>
            <CalendarDays size={18} className={isExpired ? 'text-slate-500' : 'text-primary'} />
          </div>
          <div>
            <p className="text-sm font-semibold text-text-primary">
              Current Period: {period.academicYear} {period.semester}
            </p>
            <p className="text-xs text-text-muted">
              Submissions open {formatDate(period.submissionStartDate)} → {formatDate(period.submissionDeadline)}
            </p>
          </div>
        </div>
        {!isExpired && days !== null && (
          <div className={`rounded-lg px-3 py-1.5 text-center ${days <= 7 ? 'bg-red-100' : 'bg-primary/10'}`}>
            <p className={`text-xs font-medium ${days <= 7 ? 'text-red-700' : 'text-primary'}`}>
              {days === 0 ? 'Due Today!' : `${days} days left`}
            </p>
          </div>
        )}
      </div>
    </div>
  );
}

// ---------------------------------------------------------------------------
// Main Page
// ---------------------------------------------------------------------------

export function ApplicationsPage() {
  const [applications, setApplications] = useState<InternshipApplication[]>([]);
  const [activePeriods, setActivePeriods] = useState<InternshipPeriod[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([
      getMyApplications().catch(() => [] as InternshipApplication[]),
      getActivePeriods().catch(() => [] as InternshipPeriod[]),
    ])
      .then(([apps, periods]) => {
        setApplications(apps);
        setActivePeriods(periods);
      })
      .catch(() => setError('Could not load your applications.'))
      .finally(() => setLoading(false));
  }, []);

  const approvedCount = applications.filter((a) => a.currentStatus === 'APPROVED' || a.currentStatus === 'COMPLETED').length;
  const pendingCount = applications.filter((a) => !['APPROVED', 'COMPLETED', 'REJECTED', 'INVALIDATED'].includes(a.currentStatus)).length;

  return (
    <div className="space-y-6">

      {/* Active period banner */}
      {activePeriods.length > 0 && (
        <ActivePeriodBanner period={activePeriods[0]} />
      )}

      {/* Stats */}
      <div className="grid grid-cols-3 gap-4">
        <div className="rounded-xl border border-border bg-card p-4 shadow-sm">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-sky-50">
            <FileText size={18} className="text-sky-600" />
          </div>
          <p className="mt-3 text-xs font-medium uppercase tracking-wide text-text-muted">Total</p>
          <p className="mt-0.5 text-2xl font-bold text-text-primary">{applications.length}</p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4 shadow-sm">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-amber-50">
            <Clock size={18} className="text-amber-600" />
          </div>
          <p className="mt-3 text-xs font-medium uppercase tracking-wide text-text-muted">In Progress</p>
          <p className="mt-0.5 text-2xl font-bold text-text-primary">{pendingCount}</p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4 shadow-sm">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-green-50">
            <CheckCircle2 size={18} className="text-green-600" />
          </div>
          <p className="mt-3 text-xs font-medium uppercase tracking-wide text-text-muted">Approved</p>
          <p className="mt-0.5 text-2xl font-bold text-text-primary">{approvedCount}</p>
        </div>
      </div>

      {/* Error */}
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {error}
        </div>
      )}

      {/* Loading */}
      {loading && (
        <div className="flex items-center justify-center py-12 text-sm text-text-muted">
          Loading applications...
        </div>
      )}

      {/* Applications list */}
      {!loading && applications.length > 0 && (
        <div className="space-y-4">
          {applications.map((app) => (
            <ApplicationCard key={app.id} app={app} />
          ))}
        </div>
      )}

      {/* Empty state */}
      {!loading && applications.length === 0 && !error && (
        <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-border py-16 text-center">
          <FileText size={36} className="text-text-muted" />
          <p className="mt-3 text-sm font-medium text-text-primary">No applications yet</p>
          <p className="mt-1 text-xs text-text-muted">
            Your internship applications will appear here once submitted.
          </p>
        </div>
      )}
    </div>
  );
}
