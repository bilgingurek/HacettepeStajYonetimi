import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
  Eye,
  SlidersHorizontal,
  Megaphone,
  Users,
  AlarmClock,
  BarChart2,
  ChevronLeft,
  ChevronRight,
} from 'lucide-react';
import { API_BASE_URL } from '../../services/api';
import type { FilterTab, Announcement, ApiAnnouncement } from './components/types';
import { StatCard } from './components/StatCard';
import { InternshipIcon } from './components/InternshipIcon';
import { StatusBadge } from './components/StatusBadge';
import { CompanyAvatar } from './components/CompanyAvatar';
import { AnnouncementDetailModal } from './components/AnnouncementDetailModal';
import type { InternshipIconType } from './components/types';

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

const PAGE_SIZE = 10;
const COMPANY_COLORS = ['#6366f1', '#64748b', '#f43f5e', '#0ea5e9', '#22c55e'];

function mapApiAnnouncement(item: ApiAnnouncement, idx: number): Announcement {
  return {
    id: item.id,
    title: item.title,
    department: '—',
    company: item.companyName ?? '—',
    companyInitials: (item.companyName ?? 'XX').slice(0, 2).toUpperCase(),
    companyColor: COMPANY_COLORS[idx % COMPANY_COLORS.length],
    status: item.isActive ? 'Active' : 'Expired',
    deadline: item.applicationDeadline
      ? new Date(item.applicationDeadline).toLocaleDateString('en-US', {
          month: 'short', day: 'numeric', year: 'numeric',
        })
      : '—',
    icon: (['code', 'chart', 'design'] as InternshipIconType[])[idx % 3],
    content: item.content ?? '',
    rawDeadline: item.applicationDeadline ?? undefined,
  };
}

function isExpiringSoon(rawDeadline: string | undefined): boolean {
  if (!rawDeadline) return false;
  const days = Math.ceil((new Date(rawDeadline).getTime() - Date.now()) / 86_400_000);
  return days >= 0 && days <= 7;
}

// ---------------------------------------------------------------------------
// Main Page
// ---------------------------------------------------------------------------

export function AdvertisementsPage() {
  const { t } = useTranslation('advertisements');
  const [activeTab, setActiveTab] = useState<FilterTab>('All');
  const [announcements, setAnnouncements] = useState<Announcement[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [selected, setSelected] = useState<Announcement | null>(null);

  useEffect(() => {
    setLoading(true);
    setError(null);
    fetch(`${API_BASE_URL}/api/internship-announcements`)
      .then((res) => {
        if (!res.ok) throw new Error('Failed to load announcements');
        return res.json() as Promise<ApiAnnouncement[]>;
      })
      .then((data) => {
        setAnnouncements(data.map(mapApiAnnouncement));
        setLoading(false);
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'An error occurred');
        setLoading(false);
      });
  }, []);

  // Derived stats
  const activeCount = announcements.filter((a) => a.status === 'Active').length;
  const expiringSoonCount = announcements.filter(
    (a) => a.status === 'Active' && isExpiringSoon(a.rawDeadline),
  ).length;

  const filtered = activeTab === 'All'
    ? announcements
    : announcements.filter((a) => a.status === activeTab);

  const totalPages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const paginatedItems = filtered.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  const TABS: FilterTab[] = ['All', 'Active', 'Expired'];
  const TAB_LABELS: Record<FilterTab, string> = {
    All: t('all'),
    Active: t('active'),
    Expired: t('expired'),
  };

  return (
    <div className="flex min-h-screen flex-col">

      {/* ── Breadcrumb ── */}
      <nav className="mb-5 flex items-center gap-1.5 text-xs text-text-muted">
        <Link to="/student/dashboard" className="hover:text-text-primary transition-colors">
          {t('common:sidebar.dashboard')}
        </Link>
        <span className="text-border-strong">›</span>
        <span className="font-medium text-text-primary">{t('common:sidebar.advertisements')}</span>
      </nav>

      {/* ── Page Title ── */}
      <div className="mb-6">
        <h1 className="text-h1 font-bold text-text-primary">{t('title')}</h1>
        <p className="mt-1 text-body-sm text-text-muted">
          {t('subtitle')}
        </p>
      </div>

      {/* ── Stats Row ── */}
      <div className="mb-6 flex gap-4">
        <StatCard
          label={t('totalAds')}
          value={loading ? '—' : announcements.length}
          iconBg="#ede9fe"
          icon={<Megaphone size={20} color="#7c3aed" />}
        />
        <StatCard
          label={t('active')}
          value={loading ? '—' : activeCount}
          iconBg="#e0f2fe"
          icon={<Users size={20} color="#0369a1" />}
        />
        <StatCard
          label={t('expiringSoon')}
          value={loading ? '—' : expiringSoonCount}
          iconBg="#fee2e2"
          icon={<AlarmClock size={20} color="#dc2626" />}
        />
        <StatCard
          label={t('avgApplicants')}
          value="—"
          iconBg="#fef9c3"
          icon={<BarChart2 size={20} color="#a16207" />}
        />
      </div>

      {/* ── Error State ── */}
      {error && (
        <div className="mb-6 rounded-xl border border-red-200 bg-red-50 px-5 py-4 text-sm text-red-700">
          {error}
        </div>
      )}

      {/* ── Loading State ── */}
      {loading && (
        <div className="mb-6 flex items-center justify-center rounded-xl border border-border bg-card py-16 text-sm text-text-muted">
          Loading announcements...
        </div>
      )}

      {/* ── Table Card ── */}
      {!loading && !error && (
        <div className="mb-6 flex-1 rounded-xl border border-border bg-card shadow-sm">

          {/* Table toolbar */}
          <div className="flex flex-wrap items-center justify-between gap-3 border-b border-border px-5 py-3">
            {/* Filter tabs */}
            <div className="flex items-center gap-1">
              {TABS.map((tab) => (
                <button
                  key={tab}
                  type="button"
                  onClick={() => { setActiveTab(tab); setCurrentPage(1); }}
                  className={[
                    'rounded-lg px-4 py-1.5 text-sm font-medium transition-colors',
                    activeTab === tab
                      ? 'bg-primary text-white'
                      : 'text-text-secondary hover:bg-surface hover:text-text-primary',
                  ].join(' ')}
                >
                  {TAB_LABELS[tab]}
                </button>
              ))}
            </div>

            {/* Right controls */}
            <div className="flex items-center gap-3">
              <button
                type="button"
                className="flex items-center gap-1.5 rounded-lg border border-border px-3 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-surface"
              >
                <SlidersHorizontal size={13} />
                {t('filter')}
              </button>
              <span className="text-xs font-semibold uppercase tracking-widest text-text-muted">
                {t('sortByDate')}
              </span>
            </div>
          </div>

          {/* Table */}
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-border bg-surface/50">
                  {[t('internshipTitle'), t('company'), t('status'), t('deadline'), t('actions')].map((col) => (
                    <th
                      key={col}
                      className="px-5 py-3 text-left text-xs font-semibold uppercase tracking-wider text-text-muted"
                    >
                      {col}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-border">
                {paginatedItems.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="px-5 py-10 text-center text-sm text-text-muted">
                      {t('noAnnouncements')}
                    </td>
                  </tr>
                ) : (
                  paginatedItems.map((item) => (
                    <tr key={item.id} className="transition-colors hover:bg-surface/50">
                      {/* Title */}
                      <td className="px-5 py-4">
                        <div className="flex items-center gap-3">
                          <InternshipIcon type={item.icon} />
                          <div className="min-w-0">
                            <button
                              type="button"
                              onClick={() => setSelected(item)}
                              className="bg-transparent border-none p-0 text-sm font-semibold text-primary hover:underline cursor-pointer text-left"
                            >
                              {item.title}
                            </button>
                            <p className="text-xs text-text-muted">{item.department}</p>
                          </div>
                        </div>
                      </td>

                      {/* Company */}
                      <td className="px-5 py-4">
                        <div className="flex items-center gap-2.5">
                          <CompanyAvatar
                            initials={item.companyInitials}
                            color={item.companyColor}
                          />
                          <span className="text-sm text-text-primary">{item.company}</span>
                        </div>
                      </td>

                      {/* Status */}
                      <td className="px-5 py-4">
                        <StatusBadge status={item.status} />
                      </td>

                      {/* Deadline */}
                      <td className="px-5 py-4">
                        <span className="text-sm text-text-primary">{item.deadline}</span>
                      </td>

                      {/* Actions */}
                      <td className="px-5 py-4">
                        <div className="flex items-center gap-2">
                          <button
                            type="button"
                            aria-label="View"
                            onClick={() => setSelected(item)}
                            className="flex h-7 w-7 items-center justify-center rounded-md text-text-muted transition-colors hover:bg-surface hover:text-text-primary"
                          >
                            <Eye size={15} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          {/* Table footer */}
          <div className="flex flex-wrap items-center justify-between gap-3 border-t border-border px-5 py-3">
            <p className="text-xs font-medium uppercase tracking-wide text-text-muted">
              {t('showing', {
                from: filtered.length === 0 ? 0 : (currentPage - 1) * PAGE_SIZE + 1,
                to: Math.min(currentPage * PAGE_SIZE, filtered.length),
                total: filtered.length,
              })}
            </p>

            {/* Pagination */}
            <div className="flex items-center gap-1">
              <button
                type="button"
                onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
                disabled={currentPage === 1}
                className="flex h-7 w-7 items-center justify-center rounded-md border border-border text-text-muted transition-colors hover:bg-surface disabled:opacity-40"
              >
                <ChevronLeft size={13} />
              </button>
              {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => (
                <button
                  key={page}
                  type="button"
                  onClick={() => setCurrentPage(page)}
                  className={[
                    'flex h-7 w-7 items-center justify-center rounded-md text-xs font-medium transition-colors',
                    currentPage === page
                      ? 'bg-primary text-white'
                      : 'border border-border text-text-secondary hover:bg-surface',
                  ].join(' ')}
                >
                  {page}
                </button>
              ))}
              <button
                type="button"
                onClick={() => setCurrentPage((p) => Math.min(totalPages, p + 1))}
                disabled={currentPage === totalPages}
                className="flex h-7 w-7 items-center justify-center rounded-md border border-border text-text-muted transition-colors hover:bg-surface disabled:opacity-40"
              >
                <ChevronRight size={13} />
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ── Announcement Detail Modal ── */}
      {selected && (
        <AnnouncementDetailModal
          announcement={selected}
          onClose={() => setSelected(null)}
        />
      )}
    </div>
  );
}
