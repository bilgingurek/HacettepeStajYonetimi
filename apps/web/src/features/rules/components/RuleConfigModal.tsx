import { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { X, Save } from 'lucide-react';
import type { RuleConfig } from '../types';
import { updateRuleConfig } from '../api';
import { Button } from '../../../components/Button';
import { InputField } from '../../../components/InputField';

interface Props {
  config: RuleConfig;
  onClose: () => void;
  onSaved: (updated: RuleConfig) => void;
}

export function RuleConfigModal({ config, onClose, onSaved }: Props) {
  const { t } = useTranslation(['admin', 'common']);
  const [value, setValue] = useState(config.parameterValue);
  const [enabled, setEnabled] = useState(config.enabled);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setValue(config.parameterValue);
    setEnabled(config.enabled);
  }, [config]);

  async function handleSave() {
    setSaving(true);
    setError(null);
    try {
      const updated = await updateRuleConfig(config.id, { parameterValue: value, enabled });
      onSaved(updated);
      onClose();
    } catch (e: unknown) {
      setError(String((e as { message?: unknown })?.message ?? t('admin:ruleEngine.serverError')));
    } finally {
      setSaving(false);
    }
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm"
      role="dialog"
      aria-modal="true"
    >
      <div className="w-full max-w-md rounded-card bg-card p-card-padding shadow-card mx-4">
        {/* Header */}
        <div className="flex items-center justify-between mb-5">
          <h2 className="text-h3 text-text-primary">{config.parameterKey}</h2>
          <button
            type="button"
            onClick={onClose}
            className="text-text-muted hover:text-text-primary"
            aria-label={t('common:cancel')}
          >
            <X size={20} />
          </button>
        </div>

        <p className="text-body-sm text-text-secondary mb-5">
          {t('admin:ruleEngine.modal.rule')}: <span className="font-semibold text-text-primary">{config.ruleCode}</span>{' '}·{' '}
          {t('admin:ruleEngine.modal.type')}: <span className="font-semibold text-text-primary">{config.valueType}</span>
        </p>

        {/* Value input */}
        <InputField
          label={t('admin:ruleEngine.modal.paramValue')}
          value={value}
          onChange={(e) => setValue(e.target.value)}
          id={`rule-config-value-${config.id}`}
        />

        {/* Enabled toggle */}
        <label className="mt-4 flex items-center gap-3 cursor-pointer">
          <input
            type="checkbox"
            checked={enabled}
            onChange={(e) => setEnabled(e.target.checked)}
            className="h-4 w-4 rounded-sm border-border text-primary"
            id={`rule-config-enabled-${config.id}`}
          />
          <span className="text-body-sm text-text-primary">{t('admin:ruleEngine.modal.paramEnabled')}</span>
        </label>

        {error && (
          <p className="mt-3 text-caption text-danger">{error}</p>
        )}

        {/* Actions */}
        <div className="mt-6 flex items-center justify-end gap-3">
          <Button type="button" variant="secondary" onClick={onClose} disabled={saving}>
            {t('admin:ruleEngine.actions.cancel')}
          </Button>
          <Button
            type="button"
            variant="primary"
            onClick={handleSave}
            loading={saving}
          >
            <span className="flex items-center gap-1.5">
              <Save size={14} />
              {t('admin:ruleEngine.actions.save')}
            </span>
          </Button>
        </div>
      </div>
    </div>
  );
}

