import type { StatusType } from './types';

export const STATUS_STYLES: Record<StatusType, string> = {
  Active:  'bg-green-50 text-green-700 border border-green-200',
  Expired: 'bg-slate-100 text-slate-500 border border-slate-200',
};

export function StatusBadge({ status }: { status: StatusType }) {
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${STATUS_STYLES[status]}`}>
      {status}
    </span>
  );
}
