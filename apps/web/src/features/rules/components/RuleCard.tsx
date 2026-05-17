import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Settings, AlertCircle, CheckCircle } from 'lucide-react';
import type { RuleConfig, RuleGroup } from '../types';

interface Props {
  group: RuleGroup;
  onEdit: (config: RuleConfig) => void;
}

export function RuleCard({ group, onEdit }: Props) {
  const { t } = useTranslation(['admin']);
  const [expanded, setExpanded] = useState(false);
  const anyEnabled = group.params.some((p) => p.enabled);
  
  const label = t(`admin:ruleEngine.ruleLabels.${group.ruleCode}`, { defaultValue: group.ruleCode });
  const description = t(`admin:ruleEngine.ruleDescriptions.${group.ruleCode}`, { defaultValue: '' });

  return (
    <div
      className="rounded-card bg-card shadow-card border border-border overflow-hidden"
      style={{ padding: 0 }}
    >
      {/* Header */}
      <div className="flex items-start justify-between gap-4 p-card-padding">
        <div className="flex items-start gap-4 min-w-0">
          <div
            className={[
              'flex h-11 w-11 shrink-0 items-center justify-center rounded-control',
              anyEnabled ? 'bg-primary-subtle text-primary' : 'bg-surface text-text-muted',
            ].join(' ')}
          >
            <Settings size={20} />
          </div>
          <div className="min-w-0">
            <div className="flex items-center gap-2 flex-wrap">
              <h3 className="text-h3 text-text-primary">{label}</h3>
              <span
                className={[
                  'rounded-badge px-2 py-0.5 text-micro font-semibold',
                  anyEnabled
                    ? 'bg-success-subtle text-success-fg'
                    : 'bg-surface text-text-muted',
                ].join(' ')}
              >
                {anyEnabled ? t('admin:ruleEngine.status.active') : t('admin:ruleEngine.status.disabled')}
              </span>
            </div>
            <p className="mt-1 text-body-sm text-text-secondary line-clamp-2">{description}</p>
          </div>
        </div>

        <button
          type="button"
          onClick={() => setExpanded((v) => !v)}
          className="shrink-0 text-caption font-semibold text-primary hover:underline mt-1"
        >
          {expanded ? t('admin:ruleEngine.actions.collapse') : t('admin:ruleEngine.actions.configure')}
        </button>
      </div>

      {/* Parameters */}
      {expanded && (
        <div className="border-t border-border bg-surface px-card-padding pb-card-padding pt-4 space-y-3">
          {group.params.map((param) => (
            <div
              key={param.id}
              className="flex items-center justify-between gap-4 rounded-control bg-card px-4 py-3 shadow-sm"
            >
              <div className="min-w-0">
                <p className="text-body-sm font-semibold text-text-primary">{param.parameterKey}</p>
                <p className="text-caption text-text-muted mt-0.5">
                  {t('admin:ruleEngine.modal.type')}: <span className="text-text-secondary">{param.valueType}</span>
                  {param.updatedBy ? ` · ${t('admin:ruleEngine.modal.lastUpdated', { user: param.updatedBy })}` : ''}
                </p>
              </div>
              <div className="flex shrink-0 items-center gap-4">
                <span className="text-body-sm text-text-primary font-mono bg-surface rounded px-2 py-1">
                  {param.parameterValue}
                </span>
                <button
                  type="button"
                  onClick={() => onEdit(param)}
                  className="text-caption font-semibold text-primary hover:underline"
                  title={t('admin:ruleEngine.actions.edit')}
                >
                  {t('admin:ruleEngine.actions.edit')}
                </button>
                <span
                  className={param.enabled ? 'text-success' : 'text-text-muted'}
                  title={param.enabled ? t('admin:ruleEngine.status.active') : t('admin:ruleEngine.status.disabled')}
                >
                  {param.enabled ? <CheckCircle size={16} /> : <AlertCircle size={16} />}
                </span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

