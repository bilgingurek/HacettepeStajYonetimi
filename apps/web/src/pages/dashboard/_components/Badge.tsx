import type { ReactNode } from 'react';

export type DashboardBadgeVariant = 'success' | 'warning' | 'danger' | 'info' | 'neutral';

const VARIANT_CLASSES: Record<DashboardBadgeVariant, string> = {
  success: 'bg-success-subtle text-success border border-success-border',
  warning: 'bg-warning-subtle text-warning border border-warning-border',
  danger: 'bg-danger-subtle text-danger border border-danger-border',
  info: 'bg-info-subtle text-info border border-info-border',
  neutral: 'bg-surface text-text-muted border border-border',
};

export function DashboardBadge({
  variant,
  children,
}: {
  variant: DashboardBadgeVariant;
  children: ReactNode;
}) {
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-[10px] font-bold uppercase tracking-widest ${VARIANT_CLASSES[variant]}`}
    >
      {children}
    </span>
  );
}
