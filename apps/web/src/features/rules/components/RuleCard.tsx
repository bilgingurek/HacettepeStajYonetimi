import { useState } from 'react';
import { Settings, AlertCircle, CheckCircle } from 'lucide-react';
import type { RuleConfig, RuleGroup } from '../types';

const RULE_DESCRIPTIONS: Record<string, string> = {
  MINIMUM_DURATION:
    'Validates that the internship working days meet the configured minimum threshold.',
  NO_FIRST_YEAR_INTERNSHIP:
    'Prevents first-year students from submitting internship applications.',
  DUPLICATE_ORGANIZATION:
    'Blocks internship submission at an organization where the student has already completed an internship.',
  DEADLINE_SUBMISSION_WINDOW:
    'Enforces a deadline for document submission after the internship end date.',
  REQUIRED_DOCUMENTS:
    'Ensures all mandatory documents (Report and Result) are uploaded before submission.',
  ENGLISH_REPORT:
    'Validates that the uploaded report is a properly formatted PDF document.',
};

const RULE_LABELS: Record<string, string> = {
  MINIMUM_DURATION: 'Minimum Duration',
  NO_FIRST_YEAR_INTERNSHIP: 'No First-Year Students',
  DUPLICATE_ORGANIZATION: 'Duplicate Organization',
  DEADLINE_SUBMISSION_WINDOW: 'Submission Deadline Window',
  REQUIRED_DOCUMENTS: 'Required Documents',
  ENGLISH_REPORT: 'Report Validation',
};

interface Props {
  group: RuleGroup;
  onEdit: (config: RuleConfig) => void;
}

export function RuleCard({ group, onEdit }: Props) {
  const [expanded, setExpanded] = useState(false);
  const anyEnabled = group.params.some((p) => p.enabled);
  const label = RULE_LABELS[group.ruleCode] ?? group.ruleCode;
  const description = RULE_DESCRIPTIONS[group.ruleCode] ?? '';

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
                {anyEnabled ? 'Active' : 'Disabled'}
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
          {expanded ? 'Collapse' : 'Configure'}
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
                  Type: <span className="text-text-secondary">{param.valueType}</span>
                  {param.updatedBy ? ` · Last updated by ${param.updatedBy}` : ''}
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
                  title="Edit value"
                >
                  Edit
                </button>
                <span
                  className={param.enabled ? 'text-success' : 'text-text-muted'}
                  title={param.enabled ? 'Enabled' : 'Disabled'}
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
