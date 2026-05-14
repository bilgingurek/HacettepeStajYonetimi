import type { ReactNode } from 'react';

export interface StatCardProps {
  label: string;
  value: string | number;
  icon: ReactNode;
  iconBg: string;
  badge?: string;
  sub?: string;
}

export function StatCard({ label, value, icon, iconBg, badge, sub }: StatCardProps) {
  return (
    <div className="relative flex flex-1 flex-col justify-between rounded-xl border border-border bg-card p-5 shadow-sm">
      {badge && (
        <span className="absolute right-4 top-4 rounded-full bg-green-100 px-1.5 py-0.5 text-xs font-semibold text-green-700">
          {badge}
        </span>
      )}
      <div
        className="mb-3 flex h-10 w-10 items-center justify-center rounded-xl"
        style={{ background: iconBg }}
      >
        {icon}
      </div>
      <div>
        <p className="text-xs font-medium uppercase tracking-wide text-text-muted">{label}</p>
        <p className="mt-0.5 text-2xl font-bold text-text-primary">{value}</p>
        {sub && <p className="mt-0.5 text-xs text-text-muted">{sub}</p>}
      </div>
    </div>
  );
}
