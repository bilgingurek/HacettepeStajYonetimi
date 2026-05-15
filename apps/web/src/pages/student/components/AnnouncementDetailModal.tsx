import { AlarmClock } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { Announcement } from './types';
import { InternshipIcon } from './InternshipIcon';
import { StatusBadge } from './StatusBadge';

export interface AnnouncementDetailModalProps {
  announcement: Announcement;
  onClose: () => void;
}

export function AnnouncementDetailModal({ announcement, onClose }: AnnouncementDetailModalProps) {
  const { t } = useTranslation('advertisements');

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4"
      onClick={onClose}
    >
      <div
        className="relative w-full max-w-lg rounded-xl border border-border bg-card shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Modal header */}
        <div className="flex items-start justify-between gap-4 border-b border-border px-6 py-4">
          <div className="flex items-center gap-3 min-w-0">
            <InternshipIcon type={announcement.icon} />
            <div className="min-w-0">
              <h2 className="text-base font-semibold text-text-primary leading-snug">
                {announcement.title}
              </h2>
              <p className="text-xs text-text-muted mt-0.5">{announcement.company}</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="shrink-0 flex h-7 w-7 items-center justify-center rounded-md text-text-muted hover:bg-surface hover:text-text-primary transition-colors bg-transparent border-none cursor-pointer"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <line x1="18" y1="6" x2="6" y2="18" />
              <line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        {/* Modal body */}
        <div className="px-6 py-5 space-y-4">
          {/* Meta row */}
          <div className="flex flex-wrap gap-3">
            <StatusBadge status={announcement.status} />
            {announcement.deadline !== '—' && (
              <span className="inline-flex items-center gap-1 text-xs text-text-muted">
                <AlarmClock size={13} />
                {t('deadline')}: {announcement.deadline}
              </span>
            )}
          </div>

          {/* Content */}
          {announcement.content ? (
            <div className="rounded-lg bg-surface border border-border px-4 py-3">
              <p className="text-body-sm font-medium text-text-muted uppercase tracking-wide mb-2">
                Description
              </p>
              <p className="text-sm text-text-primary whitespace-pre-wrap leading-relaxed">
                {announcement.content}
              </p>
            </div>
          ) : (
            <p className="text-sm text-text-muted italic">{t('noDescription')}</p>
          )}
        </div>

        {/* Modal footer */}
        <div className="flex justify-end border-t border-border px-6 py-4">
          <button
            type="button"
            onClick={onClose}
            className="h-9 px-4 rounded-control text-sm font-medium bg-surface text-text-primary border border-border hover:bg-card-hover transition-colors cursor-pointer"
          >
            {t('common:cancel')}
          </button>
        </div>
      </div>
    </div>
  );
}
