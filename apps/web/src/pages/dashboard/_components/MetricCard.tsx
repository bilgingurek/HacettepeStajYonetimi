import type { ReactNode } from 'react';

export type MetricAccent = 'primary' | 'success' | 'warning' | 'danger' | 'info';

const ACCENT_BG: Record<MetricAccent, string> = {
  primary: 'bg-primary-subtle text-primary',
  success: 'bg-success-subtle text-success',
  warning: 'bg-warning-subtle text-warning',
  danger: 'bg-danger-subtle text-danger',
  info: 'bg-info-subtle text-info',
};

export function MetricCard({
  icon,
  label,
  value,
  badge,
  accent = 'primary',
}: {
  icon: ReactNode;
  label: string;
  value: string | number;
  badge?: ReactNode;
  accent?: MetricAccent;
}) {
  return (
    <div className="rounded-card border border-border bg-card shadow-card p-5 flex items-center gap-4">
      <div className={`w-11 h-11 rounded-xl flex items-center justify-center flex-shrink-0 ${ACCENT_BG[accent]}`}>
        {icon}
      </div>
      <div className="flex-1 min-w-0">
        <p className="text-caption text-text-muted uppercase tracking-wide mb-0.5">{label}</p>
        <div className="flex items-end gap-2">
          <p className="text-2xl font-bold text-text-primary leading-none">{value}</p>
          {badge}
        </div>
      </div>
    </div>
  );
}
