interface BarItem {
  label: string;
  count: number;
}

interface HorizontalBarChartProps {
  items: BarItem[];
  colorClass?: string;
}

export function HorizontalBarChart({ items, colorClass = 'bg-primary' }: HorizontalBarChartProps) {
  const max = Math.max(...items.map((i) => i.count), 1);

  if (items.length === 0) {
    return <p className="text-body-sm text-text-muted text-center py-4">—</p>;
  }

  return (
    <ul className="space-y-3">
      {items.map((item) => (
        <li key={item.label}>
          <div className="flex items-center justify-between mb-1">
            <span className="text-body-sm text-text-primary font-medium">{item.label}</span>
            <span className="text-caption text-text-muted">{item.count}</span>
          </div>
          <div className="h-2 w-full rounded-full bg-border overflow-hidden">
            <div
              className={`h-full rounded-full transition-all duration-500 ${colorClass}`}
              style={{ width: `${(item.count / max) * 100}%` }}
            />
          </div>
        </li>
      ))}
    </ul>
  );
}
