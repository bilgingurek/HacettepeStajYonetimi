import { useTranslation } from 'react-i18next';
import type { InternshipStatus } from '../types/internship';

export const INTERNSHIP_STATUS_STYLES: Record<InternshipStatus, string> = {
  UNDER_REVIEW: 'bg-primary-subtle text-primary',
  APPROVED: 'bg-success-subtle text-success-fg',
  REJECTED: 'bg-danger-subtle text-danger',
  REVISION_REQUIRED: 'bg-warning-subtle text-warning-fg',
  DRAFT: 'bg-surface text-text-muted',
  SUBMITTED: 'bg-info-subtle text-primary',
  RULE_CHECK_FAILED: 'bg-danger-subtle text-danger',
  WAITING_COMPANY_CONFIRMATION: 'bg-warning-subtle text-warning-fg',
  WAITING_DOCUMENTS: 'bg-warning-subtle text-warning-fg',
  INVALIDATED: 'bg-surface text-text-muted',
  COMPLETED: 'bg-success-subtle text-success-fg',
};

type Size = 'sm' | 'md';

const SIZE_CLASSES: Record<Size, string> = {
  sm: 'px-2.5 py-0.5',
  md: 'px-3 py-1',
};

interface Props {
  status: InternshipStatus;
  i18nKeyPrefix: string;
  i18nNamespace?: string;
  size?: Size;
}

export function InternshipStatusBadge({
  status,
  i18nKeyPrefix,
  i18nNamespace,
  size = 'sm',
}: Props) {
  const { t } = useTranslation(i18nNamespace);
  const styleClass = INTERNSHIP_STATUS_STYLES[status] ?? 'bg-surface text-text-muted';
  return (
    <span
      className={`inline-flex items-center rounded-badge text-caption font-semibold ${SIZE_CLASSES[size]} ${styleClass}`}
    >
      {t(`${i18nKeyPrefix}.${status}`, status)}
    </span>
  );
}
