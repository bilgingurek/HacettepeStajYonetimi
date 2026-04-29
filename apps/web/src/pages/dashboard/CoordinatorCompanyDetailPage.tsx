import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import {
  ArrowLeft,
  Building2,
  Globe,
  MapPin,
  AlertTriangle,
  Users,
  CheckCircle,
  Clock,
  Award,
} from 'lucide-react';
import { getCompany, getCompanyInternships } from '../../features/company/api';

const SECTOR_LABELS: Record<string, string> = {
  TECHNOLOGY: 'TEKNOLOJİ',
  AEROSPACE: 'HAVACILIK',
  DEFENSE: 'SAVUNMA',
  SOFTWARE: 'YAZILIM',
  FINANCE: 'FİNANS',
  HEALTHCARE: 'SAĞLIK',
  ENERGY: 'ENERJİ',
  MANUFACTURING: 'ÜRETİM',
};

const STATUS_VARIANT: Record<string, string> = {
  APPROVED: 'bg-success-subtle text-success',
  COMPLETED: 'bg-info-subtle text-info',
  REJECTED: 'bg-danger-subtle text-danger',
  UNDER_REVIEW: 'bg-warning-subtle text-warning',
  REVISION_REQUIRED: 'bg-warning-subtle text-warning',
  RULE_CHECK_FAILED: 'bg-danger-subtle text-danger',
  SUBMITTED: 'bg-primary-subtle text-primary',
  DRAFT: 'bg-card text-text-muted',
  WAITING_COMPANY_CONFIRMATION: 'bg-warning-subtle text-warning',
  WAITING_DOCUMENTS: 'bg-warning-subtle text-warning',
  INVALIDATED: 'bg-danger-subtle text-danger',
};

function companyAbbr(name: string): string {
  const words = name.trim().split(/\s+/);
  return words.length >= 2 ? (words[0][0] + words[1][0]).toUpperCase() : name.slice(0, 2).toUpperCase();
}

function formatDate(d: string | null): string {
  if (!d) return '—';
  const [y, m, day] = d.split('-');
  return `${day}.${m}.${y}`;
}

export function CoordinatorCompanyDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { t } = useTranslation('companies');
  const { t: tStats } = useTranslation('statistics');

  const companyId = Number(id);

  const {
    data: company,
    isLoading: companyLoading,
    isError: companyError,
  } = useQuery({
    queryKey: ['company', companyId],
    queryFn: () => getCompany(companyId),
    enabled: !!companyId,
  });

  const {
    data: internships,
    isLoading: internsLoading,
  } = useQuery({
    queryKey: ['company-internships', companyId],
    queryFn: () => getCompanyInternships(companyId),
    enabled: !!companyId,
  });

  // Analytics derived from internship list
  const totalInterns = internships?.length ?? 0;
  const approvedCount = internships?.filter((i) => i.status === 'APPROVED').length ?? 0;
  const underReviewCount = internships?.filter((i) => i.status === 'UNDER_REVIEW').length ?? 0;
  const completedCount = internships?.filter((i) => i.status === 'COMPLETED').length ?? 0;

  if (companyLoading) {
    return (
      <div className="mx-auto max-w-5xl p-12 text-center">
        <p className="text-body-sm text-text-muted">{t('loading')}</p>
      </div>
    );
  }

  if (companyError || !company) {
    return (
      <div className="mx-auto max-w-5xl space-y-4">
        <button
          type="button"
          onClick={() => navigate('/coordinator/companies')}
          className="flex items-center gap-1.5 text-body-sm text-text-secondary hover:text-text-primary transition-colors"
        >
          <ArrowLeft size={15} />
          {t('detail.back')}
        </button>
        <div className="rounded-card bg-danger-subtle border border-danger/20 p-6 flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">{t('error')}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-5xl space-y-6 pb-16">

      {/* Back */}
      <button
        type="button"
        onClick={() => navigate('/coordinator/companies')}
        className="flex items-center gap-1.5 text-body-sm text-text-secondary hover:text-text-primary transition-colors"
      >
        <ArrowLeft size={15} />
        {t('detail.back')}
      </button>

      {/* Company header card */}
      <div className="rounded-card bg-card border border-border shadow-card p-6">
        <div className="flex items-start gap-5">
          {/* Avatar */}
          <div className="w-16 h-16 rounded-xl bg-primary-subtle text-primary text-xl font-bold flex items-center justify-center flex-shrink-0">
            {companyAbbr(company.name)}
          </div>

          {/* Info */}
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-3 flex-wrap">
              <h1 className="text-h1 text-text-primary">{company.name}</h1>
              {company.sector && (
                <span className="text-caption px-2.5 py-0.5 rounded-full bg-primary-subtle text-primary font-semibold">
                  {SECTOR_LABELS[company.sector] ?? company.sector}
                </span>
              )}
            </div>

            <p className="mt-2 text-body-sm text-text-secondary leading-relaxed">
              {company.description ?? t('detail.noDescription')}
            </p>

            <div className="mt-3 flex items-center gap-5 flex-wrap">
              {company.website && (
                <a
                  href={company.website}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="flex items-center gap-1.5 text-body-sm text-primary hover:underline"
                >
                  <Globe size={13} />
                  {t('detail.website')}
                </a>
              )}
              {company.address && (
                <span className="flex items-center gap-1.5 text-body-sm text-text-muted">
                  <MapPin size={13} />
                  {company.address}
                </span>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Analytics cards */}
      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-primary-subtle flex items-center justify-center flex-shrink-0">
            <Users size={18} className="text-primary" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.totalInterns')}</p>
            <p className="text-2xl font-bold text-primary">{totalInterns}</p>
          </div>
        </div>

        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-success-subtle flex items-center justify-center flex-shrink-0">
            <CheckCircle size={18} className="text-success" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.approved')}</p>
            <p className="text-2xl font-bold text-success">{approvedCount}</p>
          </div>
        </div>

        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-warning-subtle flex items-center justify-center flex-shrink-0">
            <Clock size={18} className="text-warning" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.underReview')}</p>
            <p className="text-2xl font-bold text-warning">{underReviewCount}</p>
          </div>
        </div>

        <div className="rounded-card bg-card border border-border shadow-card p-5 flex items-center gap-4">
          <div className="w-10 h-10 rounded-lg bg-info-subtle flex items-center justify-center flex-shrink-0">
            <Award size={18} className="text-info" />
          </div>
          <div>
            <p className="text-caption text-text-muted uppercase tracking-wide">{t('detail.stats.completed')}</p>
            <p className="text-2xl font-bold text-info">{completedCount}</p>
          </div>
        </div>
      </div>

      {/* Internships table */}
      <div className="rounded-card bg-card border border-border shadow-card">
        <div className="px-6 py-4 border-b border-border">
          <h2 className="text-h3 text-text-primary flex items-center gap-2">
            <Building2 size={18} className="text-primary" />
            {t('detail.internshipsTitle')}
          </h2>
        </div>

        {internsLoading ? (
          <div className="p-10 text-center">
            <p className="text-body-sm text-text-muted">{t('detail.loadingInternships')}</p>
          </div>
        ) : !internships || internships.length === 0 ? (
          <div className="p-10 text-center">
            <Building2 size={32} className="mx-auto text-text-muted mb-2" />
            <p className="text-body-sm text-text-muted">{t('detail.emptyInternships')}</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-body-sm">
              <thead>
                <tr className="border-b border-border bg-surface">
                  {(
                    [
                      'detail.internTable.student',
                      'detail.internTable.number',
                      'detail.internTable.course',
                      'detail.internTable.status',
                      'detail.internTable.dates',
                      'detail.internTable.days',
                    ] as const
                  ).map((key) => (
                    <th
                      key={key}
                      className="text-left px-6 py-3 text-caption font-medium text-text-muted uppercase tracking-wide"
                    >
                      {t(key)}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {internships.map((intern) => (
                  <tr
                    key={intern.id}
                    className="border-b border-border/50 hover:bg-card-hover transition-colors"
                  >
                    <td className="px-6 py-4 font-medium text-text-primary">{intern.studentName}</td>
                    <td className="px-6 py-4 text-text-secondary font-mono text-caption">{intern.studentNumber}</td>
                    <td className="px-6 py-4">
                      {intern.courseCode ? (
                        <span className="text-caption px-2 py-0.5 rounded bg-primary-subtle text-primary font-semibold">
                          {intern.courseCode}
                        </span>
                      ) : (
                        <span className="text-text-muted">—</span>
                      )}
                    </td>
                    <td className="px-6 py-4">
                      <span
                        className={`text-caption px-2.5 py-0.5 rounded-full font-semibold ${
                          STATUS_VARIANT[intern.status] ?? 'bg-card text-text-muted'
                        }`}
                      >
                        {tStats(`status.${intern.status}`, { defaultValue: intern.status })}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-text-secondary whitespace-nowrap">
                      {intern.startDate && intern.endDate
                        ? `${formatDate(intern.startDate)} – ${formatDate(intern.endDate)}`
                        : t('detail.noDates')}
                    </td>
                    <td className="px-6 py-4 text-text-secondary">
                      {intern.workingDays ?? '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
