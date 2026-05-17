import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ShieldCheck, AlertTriangle, RefreshCw } from 'lucide-react';
import type { RuleConfig, RuleGroup } from '../types';
import { getRuleConfigs } from '../api';
import { RuleCard } from '../components/RuleCard';
import { RuleConfigModal } from '../components/RuleConfigModal';

/** Group flat rule configs by ruleCode */
function groupByRuleCode(configs: RuleConfig[]): RuleGroup[] {
  const map = new Map<string, RuleConfig[]>();
  for (const c of configs) {
    const list = map.get(c.ruleCode) ?? [];
    list.push(c);
    map.set(c.ruleCode, list);
  }
  return Array.from(map.entries()).map(([ruleCode, params]) => ({ ruleCode, params }));
}

export function RuleEnginePage() {
  const { t } = useTranslation(['admin']);
  const [configs, setConfigs] = useState<RuleConfig[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [editTarget, setEditTarget] = useState<RuleConfig | null>(null);

  function load() {
    setLoading(true);
    setError(null);
    getRuleConfigs()
      .then(setConfigs)
      .catch((e) => setError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }

  useEffect(() => { load(); }, []);

  function handleSaved(updated: RuleConfig) {
    setConfigs((prev) => prev.map((c) => (c.id === updated.id ? updated : c)));
  }

  const groups = groupByRuleCode(configs);
  const activeCount = groups.filter((g) => g.params.some((p) => p.enabled)).length;
  const totalCount = groups.length;

  return (
    <div className="mx-auto max-w-5xl space-y-8 pb-16">
      {/* Page header */}
      <header className="flex items-start justify-between gap-4">
        <div>
          <h1 className="text-h1 text-primary flex items-center gap-2">
            <ShieldCheck size={28} />
            {t('admin:ruleEngine.title')}
          </h1>
          <p className="mt-1 text-body-sm text-text-secondary">
            {t('admin:ruleEngine.subtitle')}
          </p>
        </div>
        <button
          type="button"
          onClick={load}
          className="flex items-center gap-1.5 rounded-control px-3 py-2 text-caption font-semibold text-primary hover:bg-primary-subtle transition-colors"
          title={t('admin:ruleEngine.refresh')}
        >
          <RefreshCw size={14} />
          {t('admin:ruleEngine.refresh')}
        </button>
      </header>

      {/* Stats bar */}
      <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
        {[
          { label: t('admin:ruleEngine.stats.total'), value: totalCount },
          { label: t('admin:ruleEngine.stats.active'), value: activeCount },
          { label: t('admin:ruleEngine.stats.disabled'), value: totalCount - activeCount },
          { label: t('admin:ruleEngine.stats.phase'), value: 'APPLICATION' },
        ].map((stat) => (
          <div key={stat.label} className="rounded-card bg-card p-4 shadow-card border border-border text-center">
            <p className="text-h2 text-primary">{stat.value}</p>
            <p className="text-caption text-text-muted mt-1">{stat.label}</p>
          </div>
        ))}
      </div>

      {/* Loading */}
      {loading && (
        <div className="rounded-card bg-card p-card-padding shadow-card text-center">
          <p className="text-body-sm text-text-muted">{t('admin:ruleEngine.loading')}</p>
        </div>
      )}

      {/* Error */}
      {error && (
        <div className="rounded-card bg-danger-subtle p-card-padding flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">{error}</p>
        </div>
      )}

      {/* Rule cards */}
      {!loading && !error && (
        <section className="space-y-4">
          <h2 className="text-h3 text-text-primary">{t('admin:ruleEngine.rulesTitle')}</h2>
          {groups.length === 0 ? (
            <div className="rounded-card bg-card p-card-padding shadow-card text-center">
              <p className="text-body-sm text-text-muted">{t('admin:ruleEngine.noRules')}</p>
            </div>
          ) : (
            groups.map((group) => (
              <RuleCard
                key={group.ruleCode}
                group={group}
                onEdit={setEditTarget}
              />
            ))
          )}
        </section>
      )}

      {/* Edit modal */}
      {editTarget && (
        <RuleConfigModal
          config={editTarget}
          onClose={() => setEditTarget(null)}
          onSaved={handleSaved}
        />
      )}
    </div>
  );
}

