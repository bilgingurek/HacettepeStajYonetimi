import { Code2, BarChart, PenLine } from 'lucide-react';
import type { InternshipIconType } from './types';

export const ICON_STYLES: Record<InternshipIconType, { bg: string; text: string }> = {
  code:   { bg: '#ede9fe', text: '#7c3aed' },
  chart:  { bg: '#e0f2fe', text: '#0369a1' },
  design: { bg: '#ffe4e6', text: '#e11d48' },
};

export function InternshipIcon({ type }: { type: InternshipIconType }) {
  const { bg, text } = ICON_STYLES[type];
  const iconProps = { size: 16, color: text };
  return (
    <div
      className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg"
      style={{ background: bg }}
    >
      {type === 'code'   && <Code2  {...iconProps} />}
      {type === 'chart'  && <BarChart {...iconProps} />}
      {type === 'design' && <PenLine  {...iconProps} />}
    </div>
  );
}
