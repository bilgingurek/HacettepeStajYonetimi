import { useState, useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../features/auth/useAuth';
import { getAuditLogs } from '../../services/audit';
import type { AuditLog } from '../../types/audit';
import { SelectField } from '../../components/SelectField';
import {
  Search, Terminal, ShieldAlert, CheckCircle2, XCircle, 
  Trash2, PlusCircle, RefreshCw, LogIn, ChevronRight, ChevronDown, Database, History, X
} from 'lucide-react';

// ─── Terminal Theme Constants ────────────────────────────────────────────────
const COLORS = {
  bg: 'bg-surface-muted dark:bg-[#0c0c0c]',
  header: 'bg-surface-raised dark:bg-[#1a1a1a]',
  text: 'text-text-primary dark:text-[#d4d4d4]',
  timestamp: 'text-text-muted dark:text-zinc-500',
  user: 'text-blue-600 dark:text-blue-400',
  create: 'text-success-fg dark:text-green-400',
  update: 'text-warning-fg dark:text-amber-400',
  delete: 'text-danger-fg dark:text-red-400',
  auth: 'text-primary dark:text-purple-400',
  error: 'text-danger font-bold dark:text-red-500',
  success: 'text-success dark:text-emerald-500',
  prompt: 'text-text-muted dark:text-zinc-600',
};

// ─── Log Line Component ──────────────────────────────────────────────────────
function LogLine({ log }: { log: AuditLog }) {
  const { t } = useTranslation(['admin']);
  const [isExpanded, setIsExpanded] = useState(false);
  const isError = log.status === 'FAILED';
  
  let actionColor = COLORS.text;
  if (log.actionType.includes('CREATE')) actionColor = COLORS.create;
  else if (log.actionType.includes('UPDATE')) actionColor = COLORS.update;
  else if (log.actionType.includes('DELETE')) actionColor = COLORS.delete;
  else if (log.actionType === 'AUTH') actionColor = COLORS.auth;

  const timeStr = new Date(log.createdAt).toLocaleTimeString([], { hour12: false });
  const dateStr = new Date(log.createdAt).toLocaleDateString([], { month: 'short', day: 'numeric' });

  return (
    <div className="border-b border-black/5 dark:border-white/5 last:border-0">
      <div 
        onClick={() => setIsExpanded(!isExpanded)}
        className="group flex items-start gap-3 py-1.5 px-4 hover:bg-black/5 dark:hover:bg-white/5 transition-colors font-mono text-[13px] leading-relaxed border-l-2 border-transparent hover:border-primary/50 cursor-pointer"
      >
        <span className="shrink-0 mt-0.5 text-text-muted opacity-30 group-hover:opacity-100 transition-opacity">
          {isExpanded ? <ChevronDown size={14} /> : <ChevronRight size={14} />}
        </span>

        <span className={`${COLORS.timestamp} shrink-0 w-[130px] tabular-nums select-none`}>
          [{dateStr} {timeStr}]
        </span>
        
        <span className={`${isError ? COLORS.error : COLORS.success} shrink-0 w-[60px] uppercase select-none`}>
          {log.status === 'SUCCESS' ? '✓ OK' : '✗ ERR'}
        </span>

        <span className={`${COLORS.user} shrink-0 w-[180px] truncate select-none`} title={log.email}>
          @{log.email}
        </span>

        <span className={`${actionColor} shrink-0 w-[180px] font-bold uppercase select-none truncate`}>
          {log.actionType}
        </span>

        <span className={`${COLORS.prompt} shrink-0 w-[20px] select-none text-center`}>
          ::
        </span>

        <span className={`${COLORS.text} flex-1`}>
          {log.details || t('admin:auditLogs.noDetails')}
          {log.targetEntity && (
            <span className="ml-2 text-text-muted italic opacity-50 text-[11px]">
              ({log.targetEntity}{log.targetId ? `:#${log.targetId}` : ''})
            </span>
          )}
        </span>
      </div>

      {isExpanded && log.payload && (
        <div className="px-12 py-3 bg-black/5 dark:bg-white/5 border-t border-black/5 dark:border-white/5 animate-in slide-in-from-top-1 duration-200">
          <div className="flex items-start gap-3 text-[12px] font-mono">
            <Database size={14} className="mt-1 text-primary shrink-0 opacity-50" />
            <div className="flex-1 space-y-2">
              <div className="text-text-muted uppercase text-[10px] tracking-widest font-bold">{t('admin:auditLogs.metadataPayload')}</div>
              <pre className="text-text-primary whitespace-pre-wrap break-all bg-black/10 dark:bg-black/40 p-3 rounded border border-white/5 leading-relaxed">
                {log.payload}
              </pre>
              <div className="flex gap-4 text-[10px] text-text-muted opacity-60">
                <span>IP: {log.ipAddress || 'Unknown'}</span>
                <span>ID: #{log.id}</span>
                <span>TARGET: {log.targetEntity || 'None'}</span>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

// ─── Filter Button ───────────────────────────────────────────────────────────
function FilterTab({ 
  label, 
  active, 
  onClick, 
  icon: Icon,
  colorClass,
  activeColorClass
}: { 
  label: string; 
  active: boolean; 
  onClick: () => void;
  icon: any;
  colorClass: string;
  activeColorClass?: string;
}) {
  return (
    <button
      onClick={onClick}
      className={`
        flex items-center gap-2 px-3 py-1.5 rounded-md text-xs font-mono transition-all border
        ${active 
          ? `${activeColorClass || 'bg-primary text-white border-primary shadow-sm'} scale-[1.02]` 
          : `bg-surface dark:bg-zinc-900 border-border dark:border-zinc-800 ${colorClass} hover:border-text-muted/30`}
      `}
    >
      <Icon size={12} />
      <span>{label}</span>
      {active && <X size={10} className="ml-1 opacity-60" />}
    </button>
  );
}

// ─── Page ─────────────────────────────────────────────────────────────────────
export function AuditLogsPage() {
  const { t } = useTranslation(['admin', 'common']);
  const { token } = useAuth();
  const [searchTerm, setSearchTerm] = useState('');
  const [visibleCount, setVisibleCount] = useState(50);
  
  // Advanced Filter State
  const [selectedActions, setSelectedActions] = useState<string[]>([]);
  const [selectedStatuses, setSelectedStatuses] = useState<string[]>([]);

  const { data: logs, isLoading, isError, refetch } = useQuery({
    queryKey: ['audit-logs'],
    queryFn: () => getAuditLogs(token!),
    enabled: !!token,
    refetchInterval: 10_000,
  });

  const toggleAction = (action: string) => {
    setSelectedActions(prev => 
      prev.includes(action) ? prev.filter(a => a !== action) : [...prev, action]
    );
    setVisibleCount(50);
  };

  const toggleStatus = (status: string) => {
    setSelectedStatuses(prev => 
      prev.includes(status) ? prev.filter(s => s !== status) : [...prev, status]
    );
    setVisibleCount(50);
  };

  const clearFilters = () => {
    setSelectedActions([]);
    setSelectedStatuses([]);
    setSearchTerm('');
    setVisibleCount(50);
  };

  const filteredLogs = useMemo(() => {
    if (!logs) return [];
    return logs.filter(log => {
      // 1. Search term
      const matchesSearch = !searchTerm || 
        log.email.toLowerCase().includes(searchTerm.toLowerCase()) ||
        (log.details || '').toLowerCase().includes(searchTerm.toLowerCase()) ||
        log.actionType.toLowerCase().includes(searchTerm.toLowerCase());

      // 2. Action filters (OR logic within actions)
      const matchesAction = selectedActions.length === 0 || selectedActions.some(action => {
        if (action === 'AUTH') return log.actionType === 'AUTH';
        return log.actionType.includes(action);
      });

      // 3. Status filters (OR logic within statuses)
      const matchesStatus = selectedStatuses.length === 0 || selectedStatuses.some(status => {
        if (status === 'ERROR') return log.status === 'FAILED';
        if (status === 'SUCCESS') return log.status === 'SUCCESS';
        return true;
      });

      return matchesSearch && matchesAction && matchesStatus;
    });
  }, [logs, searchTerm, selectedActions, selectedStatuses]);

  const displayedLogs = useMemo(() => {
    return filteredLogs.slice(0, visibleCount);
  }, [filteredLogs, visibleCount]);

  const hasMore = filteredLogs.length > visibleCount;
  const isAnyFilterActive = selectedActions.length > 0 || selectedStatuses.length > 0 || searchTerm !== '';

  return (
    <div className="flex flex-col h-[calc(100vh-120px)] space-y-4">
      {/* Header Area */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-h1 text-text-primary flex items-center gap-3">
            <Terminal className="text-primary" />
            {t('admin:management.tabs.auditLogs.label')}
          </h1>
          <p className="text-body text-text-secondary mt-1">{t('admin:auditLogs.subtitle')}</p>
        </div>
        <div className="flex items-center gap-2">
          {isAnyFilterActive && (
            <button 
              onClick={clearFilters}
              className="flex items-center gap-2 px-3 py-1.5 text-xs font-medium text-danger hover:bg-danger/10 rounded-md transition-colors"
            >
              <X size={14} />
              {t('common:actions.clearFilters')}
            </button>
          )}
          <button 
            onClick={() => {
              refetch();
              setVisibleCount(50);
            }}
            className="p-2 hover:bg-bg-subtle rounded-full transition-colors text-text-muted"
            title={t('admin:auditLogs.manualRefresh')}
          >
            <RefreshCw size={20} className={isLoading ? 'animate-spin' : ''} />
          </button>
        </div>
      </div>

      {/* Advanced Control Bar */}
      <div className="grid grid-cols-1 lg:grid-cols-[1fr_auto] gap-4 bg-card dark:bg-zinc-950 p-3 rounded-lg border border-border dark:border-zinc-800 shadow-sm">
        <div className="space-y-3">
          {/* Search */}
          <div className="relative">
            <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" />
            <input
              type="text"
              placeholder={t('admin:auditLogs.searchPlaceholder')}
              value={searchTerm}
              onChange={e => {
                setSearchTerm(e.target.value);
                setVisibleCount(50);
              }}
              className="w-full pl-10 pr-4 py-2 rounded-md border border-border dark:border-zinc-800 bg-surface dark:bg-zinc-900 text-text-primary text-sm font-mono focus:outline-none focus:ring-1 focus:ring-primary shadow-inner"
            />
          </div>

          {/* Action Filters */}
          <div className="flex flex-wrap items-center gap-2">
            <span className="text-[10px] uppercase font-bold text-text-muted tracking-widest mr-2">{t('admin:auditLogs.filterActions')}:</span>
            <FilterTab 
              label={t('admin:auditLogs.categories.AUTH')} 
              active={selectedActions.includes('AUTH')} 
              onClick={() => toggleAction('AUTH')} 
              icon={LogIn} 
              colorClass="text-primary"
              activeColorClass="bg-primary text-white border-primary"
            />
            <FilterTab 
              label={t('admin:auditLogs.categories.CREATE')} 
              active={selectedActions.includes('CREATE')} 
              onClick={() => toggleAction('CREATE')} 
              icon={PlusCircle} 
              colorClass="text-success"
              activeColorClass="bg-emerald-600 text-white border-emerald-600 dark:bg-emerald-500"
            />
            <FilterTab 
              label={t('admin:auditLogs.categories.UPDATE')} 
              active={selectedActions.includes('UPDATE')} 
              onClick={() => toggleAction('UPDATE')} 
              icon={RefreshCw} 
              colorClass="text-warning-fg"
              activeColorClass="bg-amber-500 text-white border-amber-600 dark:bg-amber-600"
            />
            <FilterTab 
              label={t('admin:auditLogs.categories.DELETE')} 
              active={selectedActions.includes('DELETE')} 
              onClick={() => toggleAction('DELETE')} 
              icon={Trash2} 
              colorClass="text-danger"
              activeColorClass="bg-red-600 text-white border-red-700 dark:bg-red-500"
            />
          </div>
        </div>

        {/* Status Filters */}
        <div className="flex flex-col justify-end lg:border-l lg:pl-4 border-border dark:border-zinc-800 space-y-3">
          <div className="flex flex-col gap-2">
            <span className="text-[10px] uppercase font-bold text-text-muted tracking-widest">{t('admin:auditLogs.filterStatus')}:</span>
            <div className="flex items-center gap-2">
              <FilterTab 
                label={t('admin:auditLogs.categories.SUCCESS')} 
                active={selectedStatuses.includes('SUCCESS')} 
                onClick={() => toggleStatus('SUCCESS')} 
                icon={CheckCircle2} 
                colorClass="text-success"
                activeColorClass="bg-emerald-600 text-white border-emerald-600"
              />
              <FilterTab 
                label={t('admin:auditLogs.categories.ERROR')} 
                active={selectedStatuses.includes('ERROR')} 
                onClick={() => toggleStatus('ERROR')} 
                icon={ShieldAlert} 
                colorClass="text-danger"
                activeColorClass="bg-red-600 text-white border-red-600"
              />
            </div>
          </div>
        </div>
      </div>

      {/* Terminal View */}
      <div className={`${COLORS.bg} flex-1 rounded-xl border border-border dark:border-white/10 shadow-2xl overflow-hidden flex flex-col`}>
        {/* Terminal Title Bar */}
        <div className={`${COLORS.header} px-4 py-2 flex items-center gap-4 border-b border-border dark:border-white/5`}>
          <div className="flex gap-1.5">
            <div className="size-3 rounded-full bg-[#ff5f56]" />
            <div className="size-3 rounded-full bg-[#ffbd2e]" />
            <div className="size-3 rounded-full bg-[#27c93f]" />
          </div>
          <div className="flex-1 text-center text-[11px] font-mono text-text-muted dark:text-zinc-500 uppercase tracking-widest select-none">
            pluribus_audit_stream.sh — {displayedLogs.length} / {filteredLogs.length} {t('admin:auditLogs.nodesActive')}
          </div>
          <div className="text-text-muted opacity-50"><ChevronRight size={14} /></div>
        </div>

        {/* Stream Output */}
        <div className="flex-1 overflow-y-auto custom-scrollbar font-mono py-4 flex flex-col-reverse">
          {isLoading && displayedLogs.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-full gap-4 text-text-muted">
              <Terminal size={40} className="animate-pulse" />
              <p className="animate-pulse">{t('admin:auditLogs.loading')}</p>
            </div>
          ) : isError ? (
            <div className="flex flex-col items-center justify-center h-full gap-4 text-danger opacity-70">
              <XCircle size={40} />
              <p>{t('admin:auditLogs.error')}</p>
            </div>
          ) : displayedLogs.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-full gap-2 text-text-muted italic">
              <p>{t('admin:auditLogs.empty')}</p>
              {isAnyFilterActive && (
                <button onClick={clearFilters} className="text-primary text-xs underline mt-2 not-italic">
                  {t('common:actions.clearFilters')}
                </button>
              )}
            </div>
          ) : (
            <>
              <div className="px-4 py-2 text-text-muted opacity-50 text-[11px]">
                {t('admin:auditLogs.endOfStream')}
              </div>
              {displayedLogs.map(log => (
                <LogLine key={log.id} log={log} />
              ))}
              
              {hasMore && (
                <button
                  onClick={() => setVisibleCount(prev => prev + 50)}
                  className="mx-4 my-2 flex items-center justify-center gap-2 py-2 border border-dashed border-white/10 hover:bg-white/5 text-text-muted hover:text-text-primary transition-all rounded text-[11px]"
                >
                  <History size={14} />
                  <span>{t('admin:auditLogs.loadMore')}</span>
                </button>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
