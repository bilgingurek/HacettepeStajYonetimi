interface StatSummaryCardProps {
  label: string;
  value: string | number;
  sub?: string;
  accent?: 'success' | 'danger' | 'warning' | 'info' | 'default';
}

const accentClass: Record<NonNullable<StatSummaryCardProps['accent']>, string> = {
  success: 'text-success',
  danger: 'text-danger',
  warning: 'text-warning',
  info: 'text-primary',
  default: 'text-text-primary',
};

export function StatSummaryCard({ label, value, sub, accent = 'default' }: StatSummaryCardProps) {
  return (
    <div className="rounded-card bg-card border border-border shadow-card p-5 flex flex-col gap-1">
      <p className="text-caption text-text-muted uppercase tracking-wide">{label}</p>
      <p className={`text-h1 font-bold ${accentClass[accent]}`}>{value}</p>
      {sub && <p className="text-caption text-text-muted">{sub}</p>}
    </div>
  );
}
