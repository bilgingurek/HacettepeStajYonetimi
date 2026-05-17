import { useState, useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../features/auth/useAuth';
import { getAuditLogs } from '../../services/audit';
import type { AuditLog } from '../../types/audit';
import { SelectField } from '../../components/SelectField';
import {
  Search, Filter, Clock, User, CheckCircle2, XCircle,
  FileQuestion, Megaphone, Bell, ShieldCheck, ChevronDown, ChevronUp, ScrollText
} from 'lucide-react';

// ─── Human-readable action labels ────────────────────────────────────────────
const ACTION_LABELS: Record<string, { tr: string; en: string }> = {
  CREATE_FAQ:              { tr: 'S.S.S Oluşturuldu',        en: 'FAQ Created' },
  UPDATE_FAQ:              { tr: 'S.S.S Güncellendi',         en: 'FAQ Updated' },
  DELETE_FAQ:              { tr: 'S.S.S Pasife Alındı',       en: 'FAQ Deactivated' },
  HARD_DELETE_FAQ:         { tr: 'S.S.S Kalıcı Silindi',      en: 'FAQ Permanently Deleted' },
  CREATE_ANNOUNCEMENT:     { tr: 'Staj İlanı Oluşturuldu',   en: 'Announcement Created' },
  DEACTIVATE_ANNOUNCEMENT: { tr: 'Staj İlanı Pasife Alındı', en: 'Announcement Deactivated' },
  CREATE_NOTIFICATION:     { tr: 'Bildirim Gönderildi',       en: 'Notification Sent' },
  UPDATE_NOTIFICATION:     { tr: 'Bildirim Güncellendi',      en: 'Notification Updated' },
  DELETE_NOTIFICATION:     { tr: 'Bildirim Silindi',          en: 'Notification Deleted' },
  UPDATE_RULE_CONFIG:      { tr: 'Kural Güncellendi',         en: 'Rule Config Updated' },
};

// ─── Entity icons ─────────────────────────────────────────────────────────────
function EntityIcon({ entity }: { entity: string | null }) {
  const cls = 'size-4 shrink-0';
  if (entity === 'FAQ')          return <FileQuestion className={cls} />;
  if (entity === 'ANNOUNCEMENT') return <Megaphone className={cls} />;
  if (entity === 'NOTIFICATION') return <Bell className={cls} />;
  if (entity === 'RULE_ENGINE')  return <ShieldCheck className={cls} />;
  return <ScrollText className={cls} />;
}

// ─── Colour helpers ───────────────────────────────────────────────────────────
function actionVariant(action: string | undefined | null) {
  if (!action) return { pill: 'bg-bg-subtle text-text-muted border-border', dot: 'bg-text-muted' };
  if (action.includes('CREATE') || action.startsWith('CREATE'))
    return { pill: 'bg-primary-subtle text-primary border-primary/20', dot: 'bg-primary' };
  if (action.includes('UPDATE'))
    return { pill: 'bg-warning-subtle text-warning-fg border-warning/20', dot: 'bg-warning' };
  if (action.includes('DELETE') || action.includes('DEACTIVATE'))
    return { pill: 'bg-danger-subtle text-danger border-danger/20', dot: 'bg-danger' };
  return { pill: 'bg-bg-subtle text-text-muted border-border', dot: 'bg-text-muted' };
}

// ─── Relative time ────────────────────────────────────────────────────────────
function relativeTime(iso: string, lang: string): string {
  const diff = Date.now() - new Date(iso).getTime();
  const mins = Math.floor(diff / 60_000);
  const hours = Math.floor(mins / 60);
  const days = Math.floor(hours / 24);
  if (lang === 'tr') {
    if (mins < 1)  return 'Az önce';
    if (mins < 60) return `${mins} dakika önce`;
    if (hours < 24) return `${hours} saat önce`;
    return `${days} gün önce`;
  }
  if (mins < 1)  return 'Just now';
  if (mins < 60) return `${mins}m ago`;
  if (hours < 24) return `${hours}h ago`;
  return `${days}d ago`;
}

// ─── Row ──────────────────────────────────────────────────────────────────────
function LogRow({ log, lang }: { log: AuditLog; lang: string }) {
  const { t } = useTranslation(['admin']);
  const [expanded, setExpanded] = useState(false);
  const variant = actionVariant(log.actionType);
  const label = log.actionType
    ? (ACTION_LABELS[log.actionType]?.[lang as 'tr' | 'en'] ?? log.actionType)
    : t('admin:audit.table.unknown');

  const shortDetails = log.details?.split(' | Method:')[0] ?? '';

  return (
    <>
      <tr
        className="hover:bg-card-hover transition-colors cursor-pointer"
        onClick={() => setExpanded(p => !p)}
      >
        {/* Time */}
        <td className="px-5 py-3.5 whitespace-nowrap">
          <div className="text-body-sm font-medium text-text-primary">
            {new Date(log.createdAt).toLocaleDateString(lang === 'tr' ? 'tr-TR' : 'en-GB')}
          </div>
          <div className="text-caption text-text-muted" title={new Date(log.createdAt).toLocaleString()}>
            {relativeTime(log.createdAt, lang)}
          </div>
        </td>

        {/* User */}
        <td className="px-5 py-3.5">
          <div className="flex items-center gap-2">
            <div className="flex size-7 shrink-0 items-center justify-center rounded-full bg-primary-subtle text-primary text-caption font-bold">
              {(log.email?.[0] ?? '?').toUpperCase()}
            </div>
            <div>
              <div className="text-body-sm font-semibold text-text-primary">{log.email ?? 'Anonim'}</div>
              <div className="text-[10px] font-mono text-text-muted">{log.ipAddress ?? '—'}</div>
            </div>
          </div>
        </td>

        {/* Action */}
        <td className="px-5 py-3.5">
          <div className="flex items-center gap-2">
            <span className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-badge border text-caption font-semibold ${variant.pill}`}>
              <span className={`size-1.5 rounded-full ${variant.dot}`} />
              {label}
            </span>
          </div>
          {log.targetEntity && (
            <div className="mt-1 flex items-center gap-1 text-[10px] text-text-muted">
              <EntityIcon entity={log.targetEntity} />
              {log.targetEntity}
            </div>
          )}
        </td>

        {/* Description */}
        <td className="px-5 py-3.5 max-w-[280px]">
          <p className="text-body-sm text-text-secondary line-clamp-2">{shortDetails}</p>
        </td>

        {/* Status + expand */}
        <td className="px-5 py-3.5">
          <div className="flex items-center justify-between gap-3">
            {log.status === 'SUCCESS' ? (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-badge bg-success-subtle text-success-fg text-[10px] font-bold">
                <CheckCircle2 size={10} /> {t('admin:audit.table.statusSuccess')}
              </span>
            ) : (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-badge bg-danger-subtle text-danger text-[10px] font-bold">
                <XCircle size={10} /> {t('admin:audit.table.statusFailed')}
              </span>
            )}
            {log.details && (
              <button className="text-text-muted hover:text-text-primary transition-colors">
                {expanded ? <ChevronUp size={14} /> : <ChevronDown size={14} />}
              </button>
            )}
          </div>
        </td>
      </tr>

      {/* Expanded details */}
      {expanded && log.details && (
        <tr className="bg-bg-subtle">
          <td colSpan={5} className="px-5 py-3 border-b border-border">
            <div className="flex items-start gap-2">
              <div className="mt-0.5 shrink-0 text-text-muted"><ScrollText size={13} /></div>
              <p className="text-caption text-text-secondary font-mono break-all">{log.details}</p>
            </div>
          </td>
        </tr>
      )}
    </>
  );
}

// ─── Summary card ─────────────────────────────────────────────────────────────
function StatCard({ label, value, sub }: { label: string; value: string | number; sub?: string }) {
  return (
    <div className="bg-card border border-border rounded-card px-5 py-4 shadow-sm">
      <p className="text-caption text-text-muted">{label}</p>
      <p className="text-h3 font-bold text-text-primary mt-0.5">{value}</p>
      {sub && <p className="text-caption text-text-muted mt-0.5">{sub}</p>}
    </div>
  );
}

// ─── Page ─────────────────────────────────────────────────────────────────────
export function AuditLogsPage() {
  const { t, i18n } = useTranslation(['admin', 'common']);
  const lang = i18n.language?.startsWith('tr') ? 'tr' : 'en';
  const { token } = useAuth();
  const [searchTerm, setSearchTerm] = useState('');
  const [filterEntity, setFilterEntity] = useState('All');
  const [filterStatus, setFilterStatus] = useState('All');

  const { data: logs, isLoading, isError } = useQuery({
    queryKey: ['audit-logs'],
    queryFn: () => getAuditLogs(token!),
    enabled: !!token,
    refetchInterval: 30_000,
  });

  const entities = useMemo(
    () => ['All', ...Array.from(new Set(logs?.map(l => l.targetEntity ?? '').filter(Boolean) || []))],
    [logs]
  );

  const filteredLogs = useMemo(() => logs?.filter(log => {
    const q = searchTerm.toLowerCase();
    const matchesSearch =
      !q ||
      (log.email?.toLowerCase() || '').includes(q) ||
      (log.details?.toLowerCase() || '').includes(q) ||
      (log.targetEntity?.toLowerCase() || '').includes(q) ||
      (ACTION_LABELS[log.actionType ?? '']?.[lang] ?? log.actionType ?? '').toLowerCase().includes(q);

    const matchesEntity = filterEntity === 'All' || log.targetEntity === filterEntity;
    const matchesStatus = filterStatus === 'All' || log.status === filterStatus;

    return matchesSearch && matchesEntity && matchesStatus;
  }), [logs, searchTerm, filterEntity, filterStatus, lang]);

  // Stats
  const today = new Date().toDateString();
  const todayCount  = logs?.filter(l => new Date(l.createdAt).toDateString() === today).length ?? 0;
  const totalCount  = logs?.length ?? 0;
  const failedCount = logs?.filter(l => l.status === 'FAILED').length ?? 0;
  const successRate = totalCount > 0 ? Math.round(((totalCount - failedCount) / totalCount) * 100) : 100;

  return (
    <div className="space-y-6">
      {/* Header – breadcrumb replaces H1 */}
      <div>
        <p className="text-body text-text-secondary">{t('admin:audit.subtitle')}</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <StatCard label={t('admin:audit.stats.total')} value={totalCount} />
        <StatCard label={t('admin:audit.stats.today')} value={todayCount} />
        <StatCard label={t('admin:audit.stats.failed')} value={failedCount} sub={failedCount > 0 ? t('admin:audit.stats.failedSub') : t('admin:audit.stats.failedSubOk')} />
        <StatCard label={t('admin:audit.stats.successRate')} value={`%${successRate}`} />
      </div>

      {/* Filters */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-3 bg-card p-4 rounded-card border border-border shadow-sm">
        {/* Search */}
        <div className="relative">
          <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" />
          <input
            type="text"
            placeholder={t('admin:audit.filters.searchPlaceholder')}
            value={searchTerm}
            onChange={e => setSearchTerm(e.target.value)}
            className="w-full pl-9 pr-4 py-2 rounded-control border border-border bg-surface text-text-primary text-body-sm focus:outline-none focus:shadow-focus transition-all"
          />
        </div>

        {/* Entity filter */}
        <div className="flex items-center gap-2">
          <Filter size={15} className="text-text-muted shrink-0" />
          <SelectField
            value={filterEntity}
            onChange={e => setFilterEntity(e.target.value)}
            className="w-full"
          >
            <option value="All">{t('admin:audit.filters.allModules')}</option>
            {entities.slice(1).map(e => (
              <option key={e} value={e}>{e}</option>
            ))}
          </SelectField>
        </div>

        {/* Status filter */}
        <div className="flex items-center gap-2">
          <CheckCircle2 size={15} className="text-text-muted shrink-0" />
          <SelectField
            value={filterStatus}
            onChange={e => setFilterStatus(e.target.value)}
            className="w-full"
          >
            <option value="All">{t('admin:audit.filters.allStatuses')}</option>
            <option value="SUCCESS">{t('admin:audit.filters.success')}</option>
            <option value="FAILED">{t('admin:audit.filters.failed')}</option>
          </SelectField>
        </div>
      </div>

      {/* Table */}
      <div className="bg-card rounded-card border border-border shadow-card overflow-hidden">
        {isLoading ? (
          <div className="flex flex-col items-center justify-center gap-3 p-16 text-text-muted">
            <ScrollText size={32} className="opacity-30 animate-pulse" />
            <p>{t('common:loading')}</p>
          </div>
        ) : isError ? (
          <div className="flex flex-col items-center justify-center gap-3 p-16 text-danger">
            <XCircle size={32} className="opacity-50" />
            <p>{t('admin:audit.error')}</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="bg-bg-subtle border-b border-border">
                  {[
                    { icon: <Clock size={13} />, label: t('admin:audit.table.time') },
                    { icon: <User size={13} />, label: t('admin:audit.table.user') },
                    { icon: null, label: t('admin:audit.table.action') },
                    { icon: null, label: t('admin:audit.table.description') },
                    { icon: null, label: t('admin:audit.table.status') },
                  ].map(col => (
                    <th key={col.label} className="px-5 py-3.5 text-[10px] font-bold text-text-muted uppercase tracking-widest">
                      <div className="flex items-center gap-1.5">{col.icon}{col.label}</div>
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-border">
                {filteredLogs?.map(log => (
                  <LogRow key={log.id} log={log} lang={lang} />
                ))}
                {filteredLogs?.length === 0 && (
                  <tr>
                    <td colSpan={5} className="px-5 py-16 text-center">
                      <div className="flex flex-col items-center gap-3 text-text-muted">
                        <ScrollText size={32} className="opacity-20" />
                        <p className="text-body-sm italic">{t('admin:audit.noResults')}</p>
                      </div>
                    </td>
                  </tr>
                )}
              </tbody>
            </table>

            {/* Footer */}
            {(filteredLogs?.length ?? 0) > 0 && (
              <div className="px-5 py-3 border-t border-border bg-bg-subtle text-caption text-text-muted">
                {filteredLogs?.length !== totalCount
                  ? t('admin:audit.footerFiltered', { count: filteredLogs?.length, total: totalCount })
                  : t('admin:audit.footer', { count: filteredLogs?.length })}
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
