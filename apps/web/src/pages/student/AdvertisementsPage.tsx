import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  Eye,
  SlidersHorizontal,
  Megaphone,
  Users,
  AlarmClock,
  BarChart2,
  Code2,
  BarChart,
  PenLine,
  ChevronLeft,
  ChevronRight,
  Headphones,
  BookOpen,
} from 'lucide-react';
import { API_BASE_URL } from '../../services/api';
import { useAuth } from '../../features/auth/useAuth';

// ---------------------------------------------------------------------------
// Types
// ---------------------------------------------------------------------------

type FilterTab = 'All' | 'Active' | 'Expired' | 'Draft';
type StatusType = 'Active' | 'Expired' | 'Draft';
type InternshipIconType = 'code' | 'chart' | 'design';

interface Announcement {
  id: number;
  title: string;
  department: string;
  company: string;
  companyInitials: string;
  companyColor: string;
  status: StatusType;
  deadline: string;
  icon: InternshipIconType;
  content?: string;
  rawDeadline?: string;
}

// ---------------------------------------------------------------------------
// Static mock data (mirrors what the API will eventually return)
// ---------------------------------------------------------------------------

const MOCK_ANNOUNCEMENTS: Announcement[] = [
  {
    id: 1,
    title: 'Software Engineer Intern',
    department: 'Engineering Department',
    company: 'TechNova Systems',
    companyInitials: 'TN',
    companyColor: '#6366f1',
    status: 'Active',
    deadline: 'Oct 30, 2023',
    icon: 'code',
  },
  {
    id: 2,
    title: 'Data Analyst Intern',
    department: 'Finance & Analytics',
    company: 'Global FinCorp',
    companyInitials: 'GF',
    companyColor: '#64748b',
    status: 'Expired',
    deadline: 'Sep 15, 2023',
    icon: 'chart',
  },
  {
    id: 3,
    title: 'UI/UX Design Intern',
    department: 'Design & Creative',
    company: 'Creative Studio AI',
    companyInitials: 'CS',
    companyColor: '#f43f5e',
    status: 'Draft',
    deadline: 'Nov 12, 2023',
    icon: 'design',
  },
];

// ---------------------------------------------------------------------------
// Sub-components
// ---------------------------------------------------------------------------

const ICON_STYLES: Record<InternshipIconType, { bg: string; text: string }> = {
  code:   { bg: '#ede9fe', text: '#7c3aed' },
  chart:  { bg: '#e0f2fe', text: '#0369a1' },
  design: { bg: '#ffe4e6', text: '#e11d48' },
};

function InternshipIcon({ type }: { type: InternshipIconType }) {
  const { bg, text } = ICON_STYLES[type];
  const iconProps = { size: 16, color: text };
  return (
    <div
      className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg"
      style={{ background: bg }}
    >
      {type === 'code'   && <Code2  {...iconProps} />}
      {type === 'chart'  && <BarChart {...iconProps} />}
      {type === 'design' && <PenLine  {...iconProps} />}
    </div>
  );
}

const STATUS_STYLES: Record<StatusType, string> = {
  Active:  'bg-green-50 text-green-700 border border-green-200',
  Expired: 'bg-slate-100 text-slate-500 border border-slate-200',
  Draft:   'bg-sky-50 text-sky-700 border border-sky-200',
};

function StatusBadge({ status }: { status: StatusType }) {
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${STATUS_STYLES[status]}`}>
      {status}
    </span>
  );
}

function CompanyAvatar({ initials, color }: { initials: string; color: string }) {
  return (
    <div
      className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full text-xs font-semibold text-white"
      style={{ background: color }}
    >
      {initials}
    </div>
  );
}

// ---------------------------------------------------------------------------
// Stat Card
// ---------------------------------------------------------------------------

interface StatCardProps {
  label: string;
  value: string | number;
  icon: React.ReactNode;
  iconBg: string;
  badge?: string;
  sub?: string;
}

function StatCard({ label, value, icon, iconBg, badge, sub }: StatCardProps) {
  return (
    <div className="relative flex flex-1 flex-col justify-between rounded-xl border border-border bg-card p-5 shadow-sm">
      {badge && (
        <span className="absolute right-4 top-4 rounded-full bg-green-100 px-1.5 py-0.5 text-xs font-semibold text-green-700">
          {badge}
        </span>
      )}
      <div
        className="mb-3 flex h-10 w-10 items-center justify-center rounded-xl"
        style={{ background: iconBg }}
      >
        {icon}
      </div>
      <div>
        <p className="text-xs font-medium uppercase tracking-wide text-text-muted">{label}</p>
        <p className="mt-0.5 text-2xl font-bold text-text-primary">{value}</p>
        {sub && <p className="mt-0.5 text-xs text-text-muted">{sub}</p>}
      </div>
    </div>
  );
}

// ---------------------------------------------------------------------------
// Main Page
// ---------------------------------------------------------------------------

export function AdvertisementsPage() {
  const { token } = useAuth();
  const [activeTab, setActiveTab] = useState<FilterTab>('All');
  const [announcements, setAnnouncements] = useState<Announcement[]>(MOCK_ANNOUNCEMENTS);
  const [currentPage, setCurrentPage] = useState(1);
  const [selected, setSelected] = useState<Announcement | null>(null);
  const totalPages = 3;
  const totalCount = 32;

  // Attempt to load real data from the API (falls back to mock on error)
  useEffect(() => {
    if (!token) return;
    fetch(`${API_BASE_URL}/api/internship-announcements`, {
      headers: { Authorization: `Bearer ${token}` },
    })
      .then((res) => {
        if (!res.ok) throw new Error('Unauthorized or no data');
        return res.json() as Promise<{
          id: number;
          title: string;
          companyName: string;
          applicationDeadline: string;
          isActive: boolean;
        }[]>;
      })
      .then((data) => {
        if (!data.length) return; // keep mock data if API returns empty
        const mapped: Announcement[] = data.map((item, idx) => ({
          id: item.id,
          title: item.title,
          department: '—',
          company: item.companyName ?? '—',
          companyInitials: (item.companyName ?? 'XX').slice(0, 2).toUpperCase(),
          companyColor: ['#6366f1', '#64748b', '#f43f5e', '#0ea5e9', '#22c55e'][idx % 5],
          status: item.isActive ? 'Active' : 'Expired',
          deadline: item.applicationDeadline
            ? new Date(item.applicationDeadline).toLocaleDateString('en-US', {
                month: 'short', day: 'numeric', year: 'numeric',
              })
            : '—',
          icon: (['code', 'chart', 'design'] as InternshipIconType[])[idx % 3],
          content: (item as unknown as { content?: string }).content ?? '',
          rawDeadline: item.applicationDeadline ?? undefined,
        }));
        setAnnouncements(mapped);
      })
      .catch(() => { /* silently keep mock data */ });
  }, [token]);

  const filtered = activeTab === 'All'
    ? announcements
    : announcements.filter((a) => a.status === activeTab);

  const TABS: FilterTab[] = ['All', 'Active', 'Expired', 'Draft'];

  return (
    <div className="flex min-h-screen flex-col">

      {/* ── Breadcrumb ── */}
      <nav className="mb-5 flex items-center gap-1.5 text-xs text-text-muted">
        <Link to="/student/dashboard" className="hover:text-text-primary transition-colors">
          Dashboard
        </Link>
        <span className="text-border-strong">›</span>
        <span className="font-medium text-text-primary">Advertisements</span>
      </nav>

      {/* ── Page Title ── */}
      <div className="mb-6">
        <h1 className="text-h1 font-bold text-text-primary">Internship Advertisements</h1>
        <p className="mt-1 text-body-sm text-text-muted">
          Review, track, and manage all active internship listings across your departments.
        </p>
      </div>

      {/* ── Stats Row ── */}
      <div className="mb-6 flex gap-4">
        <StatCard
          label="Total Advertisements"
          value="32"
          badge="+15.6%"
          sub="+5 this month"
          iconBg="#ede9fe"
          icon={<Megaphone size={20} color="#7c3aed" />}
        />
        <StatCard
          label="Active Applications"
          value="214"
          iconBg="#e0f2fe"
          icon={<Users size={20} color="#0369a1" />}
        />
        <StatCard
          label="Expiring Soon"
          value="5"
          iconBg="#fee2e2"
          icon={<AlarmClock size={20} color="#dc2626" />}
        />
        <StatCard
          label="Average Applicants/Ad"
          value="12"
          iconBg="#fef9c3"
          icon={<BarChart2 size={20} color="#a16207" />}
        />
      </div>

      {/* ── Table Card ── */}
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
                {tab}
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
              Filter
            </button>
            <span className="text-xs font-semibold uppercase tracking-widest text-text-muted">
              Sort by: Date Added
            </span>
          </div>
        </div>

        {/* Table */}
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-border bg-surface/50">
                {['Internship Title', 'Company', 'Status', 'Deadline', 'Actions'].map((col) => (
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
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={5} className="px-5 py-10 text-center text-sm text-text-muted">
                    No announcements found.
                  </td>
                </tr>
              ) : (
                filtered.map((item) => (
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
            Showing 1 to {filtered.length} of {totalCount} advertisements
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
            {[1, 2, 3].map((page) => (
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

      {/* ── Support Banner ── */}
      <div className="mb-6 flex items-center justify-between gap-4 rounded-xl bg-[#1e1b6e] px-6 py-5">
        <div className="flex items-center gap-4">
          <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-white/10">
            <Headphones size={22} className="text-white" />
          </div>
          <div>
            <p className="font-semibold text-white">Need assistance with your portal?</p>
            <p className="mt-0.5 text-sm text-indigo-200">
              Our support team is available Mon-Fri, 9AM-5PM for all institutional queries.
            </p>
          </div>
        </div>
        <div className="flex shrink-0 items-center gap-2">
          <button
            type="button"
            className="rounded-lg border border-white/40 px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-white/10"
          >
            Contact Support
          </button>
          <button
            type="button"
            className="flex items-center gap-1.5 rounded-lg bg-white px-4 py-2 text-sm font-medium text-[#1e1b6e] transition-colors hover:bg-indigo-50"
          >
            <BookOpen size={14} />
            Documentation
          </button>
        </div>
      </div>

      {/* ── Page Footer ── */}
      <footer className="border-t border-border py-4">
        <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-text-muted">
          <span>© 2023 ACADEMIC CURATOR - INSTITUTION ADMIN PANEL</span>
          <div className="flex items-center gap-4">
            <Link to="/privacy" className="hover:text-text-primary transition-colors uppercase tracking-wide">
              Privacy Policy
            </Link>
            <Link to="/terms" className="hover:text-text-primary transition-colors uppercase tracking-wide">
              Terms of Service
            </Link>
            <a href="#" className="hover:text-text-primary transition-colors uppercase tracking-wide">
              Accessibility
            </a>
          </div>
        </div>
      </footer>

      {/* ── Announcement Detail Modal ── */}
      {selected && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4"
          onClick={() => setSelected(null)}
        >
          <div
            className="relative w-full max-w-lg rounded-xl border border-border bg-card shadow-xl"
            onClick={(e) => e.stopPropagation()}
          >
            {/* Modal header */}
            <div className="flex items-start justify-between gap-4 border-b border-border px-6 py-4">
              <div className="flex items-center gap-3 min-w-0">
                <InternshipIcon type={selected.icon} />
                <div className="min-w-0">
                  <h2 className="text-base font-semibold text-text-primary leading-snug">
                    {selected.title}
                  </h2>
                  <p className="text-xs text-text-muted mt-0.5">{selected.company}</p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setSelected(null)}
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
                <StatusBadge status={selected.status} />
                {selected.deadline !== '—' && (
                  <span className="inline-flex items-center gap-1 text-xs text-text-muted">
                    <AlarmClock size={13} />
                    Deadline: {selected.deadline}
                  </span>
                )}
              </div>

              {/* Content */}
              {selected.content ? (
                <div className="rounded-lg bg-surface border border-border px-4 py-3">
                  <p className="text-body-sm font-medium text-text-muted uppercase tracking-wide mb-2">
                    Description
                  </p>
                  <p className="text-sm text-text-primary whitespace-pre-wrap leading-relaxed">
                    {selected.content}
                  </p>
                </div>
              ) : (
                <p className="text-sm text-text-muted italic">No description available.</p>
              )}
            </div>

            {/* Modal footer */}
            <div className="flex justify-end border-t border-border px-6 py-4">
              <button
                type="button"
                onClick={() => setSelected(null)}
                className="h-9 px-4 rounded-control text-sm font-medium bg-surface text-text-primary border border-border hover:bg-card-hover transition-colors cursor-pointer"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
