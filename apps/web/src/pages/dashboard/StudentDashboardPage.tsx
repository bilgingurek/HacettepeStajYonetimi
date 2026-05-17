import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { FileText, Clock, CheckCircle2, CalendarClock, AlertTriangle } from 'lucide-react';
import { API_BASE_URL } from '../../services/api';
import { getMyApplications } from '../../services/internshipApplication';
import { getActivePeriods } from '../../services/internshipPeriod';
import type { InternshipApplication, InternshipPeriod, InternshipStatus } from '../../types/internship';

const STATUS_LABEL: Partial<Record<InternshipStatus, string>> = {
  DRAFT: 'Draft',
  SUBMITTED: 'Submitted',
  RULE_CHECK_FAILED: 'Rule Check Failed',
  WAITING_COMPANY_CONFIRMATION: 'Awaiting Company',
  WAITING_DOCUMENTS: 'Waiting Documents',
  UNDER_REVIEW: 'Under Review',
  REVISION_REQUIRED: 'Revision Required',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
  INVALIDATED: 'Invalidated',
  COMPLETED: 'Completed',
};

const STATUS_COLOR: Partial<Record<InternshipStatus, string>> = {
  APPROVED: 'text-green-600',
  COMPLETED: 'text-emerald-600',
  REJECTED: 'text-red-500',
  INVALIDATED: 'text-slate-400',
  UNDER_REVIEW: 'text-indigo-600',
  SUBMITTED: 'text-sky-600',
  DRAFT: 'text-slate-500',
};

function formatDate(iso: string | null) {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' });
}

function daysUntil(iso: string): number {
  return Math.ceil((new Date(iso).getTime() - Date.now()) / 86_400_000);
}

export function StudentDashboardPage() {
  const { t } = useTranslation(['common', 'dashboard']);
  const [backendMsg, setBackendMsg] = useState<string | null>(null);
  const [applications, setApplications] = useState<InternshipApplication[]>([]);
  const [activePeriods, setActivePeriods] = useState<InternshipPeriod[]>([]);

  useEffect(() => {
    fetch(`${API_BASE_URL}/api/health`)
      .then((res) => {
        if (!res.ok) throw new Error();
        return res.json();
      })
      .then((d) => setBackendMsg(`${d.service}: ${d.status}`))
      .catch(() => setBackendMsg(t('common:backendError')));

    getMyApplications().then(setApplications).catch(() => {});
    getActivePeriods().then(setActivePeriods).catch(() => {});
  }, [t]);

  const currentPeriod = activePeriods[0] ?? null;
  const days = currentPeriod ? daysUntil(currentPeriod.submissionDeadline) : null;
  const latestApp = applications[0] ?? null;

  return (
    <div className="space-y-6">

      <div className="grid grid-cols-3 gap-6">
        <div className="col-span-2 space-y-6">
          {/* Backend status */}
          <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
            <h2 className="text-h3 text-text-primary">{t('dashboard:backendStatus')}</h2>
            <p className="mt-2 text-body text-text-secondary">
              {backendMsg ?? t('common:loading')}
            </p>
          </div>

          {/* Application Status Card */}
          <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
            <div className="flex items-center justify-between">
              <h2 className="text-h3 text-text-primary">{t('dashboard:student.internshipApplicationTitle')}</h2>
              <Link
                to="/student/application-status"
                className="text-xs font-medium text-primary hover:underline"
              >
                {t('dashboard:student.viewAll')}
              </Link>
            </div>

            {latestApp ? (
              <div className="mt-4 space-y-3">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <p className="text-sm font-medium text-text-primary">
                      {latestApp.title ?? `${latestApp.internshipType} Internship`}
                    </p>
                    {latestApp.periodLabel && (
                      <p className="mt-0.5 text-xs text-text-muted">{latestApp.periodLabel}</p>
                    )}
                  </div>
                  <span
                    className={`text-xs font-semibold ${STATUS_COLOR[latestApp.currentStatus] ?? 'text-text-secondary'}`}
                  >
                    {STATUS_LABEL[latestApp.currentStatus] ?? latestApp.currentStatus}
                  </span>
                </div>
                <div className="grid grid-cols-2 gap-2 text-xs text-text-muted">
                  <span>
                    {t('dashboard:student.start')}{' '}
                    <span className="font-medium text-text-primary">{formatDate(latestApp.startDate)}</span>
                  </span>
                  <span>
                    {t('dashboard:student.end')}{' '}
                    <span className="font-medium text-text-primary">{formatDate(latestApp.endDate)}</span>
                  </span>
                </div>
                <Link
                  to="/student/application-status"
                  className="inline-flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-surface"
                >
                  <FileText size={13} />
                  {t('dashboard:student.trackStatus')}
                </Link>
              </div>
            ) : (
              <p className="mt-2 text-body text-text-secondary">
                {t('dashboard:student.noApplicationDesc')}
              </p>
            )}
          </div>
        </div>

        <div className="space-y-6">
          {/* Active Period / Deadline */}
          <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
            <h2 className="text-h3 text-text-primary">{t('dashboard:deadlinesAlerts')}</h2>

            {currentPeriod ? (
              <div className="mt-3 space-y-2">
                <p className="text-xs font-medium text-text-primary">
                  {currentPeriod.academicYear} {currentPeriod.semester}
                </p>
                <div className="flex items-center gap-2 text-xs text-text-muted">
                  <CalendarClock size={13} />
                  <span>
                    {t('dashboard:student.deadlineLabel')}{' '}
                    <span className="font-medium text-text-primary">
                      {formatDate(currentPeriod.submissionDeadline)}
                    </span>
                  </span>
                </div>
                {days !== null && (
                  <div
                    className={`flex items-center gap-1.5 rounded-lg px-2.5 py-1.5 text-xs font-medium ${
                      days < 0
                        ? 'bg-slate-100 text-slate-500'
                        : days <= 7
                          ? 'bg-red-50 text-red-700'
                          : 'bg-amber-50 text-amber-700'
                    }`}
                  >
                    {days > 0 && days <= 7 && <AlertTriangle size={12} />}
                    {days < 0 ? t('dashboard:student.deadlinePassed') : days === 0 ? t('dashboard:student.deadlineToday') : t('dashboard:student.daysLeft', { count: days })}
                  </div>
                )}
              </div>
            ) : (
              <p className="mt-2 text-body-sm text-text-secondary">{t('dashboard:deadlinesAlertsDesc')}</p>
            )}
          </div>

          {/* Quick Stats */}
          <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
            <h2 className="text-h3 text-text-primary">{t('dashboard:quickActions')}</h2>
            <div className="mt-3 space-y-2.5">
              <div className="flex items-center justify-between text-xs">
                <span className="flex items-center gap-1.5 text-text-muted">
                  <FileText size={13} /> {t('dashboard:student.totalApplications')}
                </span>
                <span className="font-semibold text-text-primary">{applications.length}</span>
              </div>
              <div className="flex items-center justify-between text-xs">
                <span className="flex items-center gap-1.5 text-text-muted">
                  <Clock size={13} /> {t('dashboard:student.inProgress')}
                </span>
                <span className="font-semibold text-text-primary">
                  {
                    applications.filter(
                      (a) =>
                        !['APPROVED', 'COMPLETED', 'REJECTED', 'INVALIDATED'].includes(a.currentStatus),
                    ).length
                  }
                </span>
              </div>
              <div className="flex items-center justify-between text-xs">
                <span className="flex items-center gap-1.5 text-text-muted">
                  <CheckCircle2 size={13} /> {t('dashboard:student.approved')}
                </span>
                <span className="font-semibold text-green-600">
                  {
                    applications.filter(
                      (a) => a.currentStatus === 'APPROVED' || a.currentStatus === 'COMPLETED',
                    ).length
                  }
                </span>
              </div>
            </div>
            <Link
              to="/student/application-status"
              className="mt-4 flex items-center gap-1.5 rounded-lg bg-primary px-3 py-2 text-xs font-medium text-white hover:bg-primary/90"
            >
              <FileText size={13} />
              {t('dashboard:student.viewMyApplications')}
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}
