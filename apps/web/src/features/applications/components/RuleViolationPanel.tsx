import { AlertTriangle, AlertCircle } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { RuleEvaluationSummary } from '../types';

interface Props {
  summary: RuleEvaluationSummary;
}

const SEVERITY_STYLES = {
  BLOCKING: {
    wrapper: 'bg-danger-subtle border border-danger/20',
    icon: <AlertTriangle size={16} />,
    iconClass: 'text-danger',
    badge: 'bg-danger text-white',
  },
  WARNING: {
    wrapper: 'bg-warning-subtle border border-warning/20',
    icon: <AlertCircle size={16} />,
    iconClass: 'text-warning-fg',
    badge: 'bg-warning-subtle text-warning-fg border border-warning/30',
  },
  INFO: {
    wrapper: 'bg-surface border border-border',
    icon: <AlertCircle size={16} />,
    iconClass: 'text-text-muted',
    badge: 'bg-surface text-text-muted border border-border',
  },
} as const;

export function RuleViolationPanel({ summary }: Props) {
  const { t } = useTranslation('applications');
  const failed = summary.results.filter((r) => r.status === 'FAILED' || r.status === 'ERROR');

  if (failed.length === 0) return null;

  return (
    <div className="rounded-card border border-danger/30 bg-danger-subtle p-card-padding shadow-card">
      <div className="mb-4 flex items-start gap-3">
        <AlertTriangle size={20} className="shrink-0 text-danger mt-0.5" />
        <div>
          <h3 className="text-h4 text-text-primary">{t('ruleViolations.blockedTitle')}</h3>
          <p className="mt-1 text-body-sm text-text-secondary">
            {summary.hasBlockingFailure
              ? t('ruleViolations.blockedDesc')
              : t('ruleViolations.warningDesc')}
          </p>
        </div>
      </div>

      <div className="space-y-3">
        {failed.map((r) => {
          const sev = r.severity in SEVERITY_STYLES ? r.severity : 'INFO';
          const cfg = SEVERITY_STYLES[sev as keyof typeof SEVERITY_STYLES];
          return (
            <div
              key={r.ruleCode}
              className={`rounded-control px-4 py-3 flex items-start gap-3 ${cfg.wrapper}`}
            >
              <span className={`shrink-0 mt-0.5 ${cfg.iconClass}`}>{cfg.icon}</span>
              <div className="min-w-0">
                <div className="flex items-center gap-2 flex-wrap">
                  <span className="text-body-sm font-semibold text-text-primary">{r.ruleName}</span>
                  <span className={`rounded-badge px-2 py-0.5 text-micro font-semibold ${cfg.badge}`}>
                    {t(`ruleViolations.severity.${r.severity}`, r.severity)}
                  </span>
                </div>
                <p className="mt-1 text-body-sm text-text-secondary">{r.message}</p>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
