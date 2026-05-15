import { useState } from 'react';

interface DonutSlice {
  label: string;
  value: number;
  color: string;
}

interface DonutChartProps {
  slices: DonutSlice[];
  centerValue: string | number;
  centerLabel: string;
}

function polarToCartesian(cx: number, cy: number, r: number, deg: number) {
  const rad = ((deg - 90) * Math.PI) / 180;
  return { x: cx + r * Math.cos(rad), y: cy + r * Math.sin(rad) };
}

function describeArc(cx: number, cy: number, r: number, startDeg: number, endDeg: number) {
  const start = polarToCartesian(cx, cy, r, startDeg);
  const end = polarToCartesian(cx, cy, r, endDeg);
  const largeArc = endDeg - startDeg > 180 ? 1 : 0;
  return `M ${start.x.toFixed(2)} ${start.y.toFixed(2)} A ${r} ${r} 0 ${largeArc} 1 ${end.x.toFixed(2)} ${end.y.toFixed(2)}`;
}

export function DonutChart({ slices, centerValue, centerLabel }: DonutChartProps) {
  const [hovered, setHovered] = useState<number | null>(null);

  const size = 200;
  const cx = size / 2;
  const cy = size / 2;
  const r = 72;
  const strokeWidth = 24;
  const total = slices.reduce((s, x) => s + x.value, 0);

  let cumDeg = 0;
  const segments = slices.map((slice) => {
    const deg = total > 0 ? (slice.value / total) * 360 : 0;
    const start = cumDeg;
    const end = cumDeg + Math.min(deg, 359.99);
    cumDeg += deg;
    return { ...slice, start, end };
  });

  const activeSlice = hovered !== null ? slices[hovered] : null;

  return (
    <div className="flex items-center gap-8">

      {/* Donut */}
      <div
        className="relative flex-shrink-0"
        style={{ width: size, height: size }}
      >
        <svg width={size} height={size}>
          <circle
            cx={cx} cy={cy} r={r}
            fill="none"
            stroke="var(--color-border)"
            strokeWidth={strokeWidth}
          />
          {segments.map((seg, i) => (
            <path
              key={i}
              d={describeArc(cx, cy, r, seg.start, seg.end)}
              fill="none"
              stroke={seg.color}
              strokeWidth={hovered === i ? strokeWidth + 6 : strokeWidth}
              strokeLinecap="butt"
              style={{ transition: 'stroke-width 0.15s ease', cursor: 'pointer' }}
              onMouseEnter={() => setHovered(i)}
              onMouseLeave={() => setHovered(null)}
            />
          ))}
        </svg>
        <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
          {activeSlice ? (
            <>
              <span className="text-2xl font-bold text-text-primary leading-none">{activeSlice.value}</span>
              <span className="text-caption text-text-muted mt-1 text-center max-w-[80px] leading-tight">{activeSlice.label}</span>
            </>
          ) : (
            <>
              <span className="text-2xl font-bold text-text-primary leading-none">{centerValue}</span>
              <span className="text-caption text-text-muted mt-1">{centerLabel}</span>
            </>
          )}
        </div>
      </div>

      {/* Legend */}
      <div className="flex-1 space-y-4">
        {slices.map((slice, i) => {
          const pct = total > 0 ? Math.round((slice.value / total) * 100) : 0;
          const isHovered = hovered === i;
          return (
            <div
              key={i}
              className={`rounded-lg p-3 cursor-default transition-colors ${isHovered ? 'bg-surface' : ''}`}
              onMouseEnter={() => setHovered(i)}
              onMouseLeave={() => setHovered(null)}
            >
              <div className="flex items-center justify-between mb-1.5">
                <div className="flex items-center gap-2">
                  <span
                    className="w-2.5 h-2.5 rounded-full flex-shrink-0"
                    style={{ background: slice.color }}
                  />
                  <span className="text-body-sm font-medium text-text-primary">{slice.label}</span>
                </div>
                <div className="flex items-center gap-2 ml-4">
                  <span className="text-body-sm font-bold text-text-primary">{slice.value}</span>
                  <span
                    className="text-caption font-semibold w-9 text-right"
                    style={{ color: slice.color }}
                  >
                    {pct}%
                  </span>
                </div>
              </div>
              <div className="h-1.5 rounded-full bg-border overflow-hidden">
                <div
                  className="h-full rounded-full transition-all duration-500"
                  style={{ width: `${pct}%`, background: slice.color }}
                />
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
