import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Building2, AlertTriangle, Search } from 'lucide-react';
import { getCompanies, getCompanySectors } from '../../features/company/api';
import { mergeDefaultCompanySectors } from '../../features/company/sectors';
import type { CompanyDTO } from '../../features/company/types';

function companyAbbr(name: string): string {
  const words = name.trim().split(/\s+/);
  if (words.length >= 2) return (words[0][0] + words[1][0]).toUpperCase();
  return name.slice(0, 2).toUpperCase();
}

const SECTOR_COLORS: Record<string, string> = {
  TECHNOLOGY: 'bg-primary-subtle text-primary',
  AEROSPACE: 'bg-info-subtle text-info',
  DEFENSE: 'bg-warning-subtle text-warning',
  SOFTWARE: 'bg-success-subtle text-success',
};

function sectorClass(sector: string | null): string {
  return sector ? (SECTOR_COLORS[sector.toUpperCase()] ?? 'bg-primary-subtle text-primary') : 'bg-primary-subtle text-primary';
}

export function CoordinatorCompaniesPage() {
  const { t } = useTranslation('companies');
  const navigate = useNavigate();
  const [search, setSearch] = useState('');

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['coordinator-companies'],
    queryFn: getCompanies,
  });

  const { data: sectors = [] } = useQuery({
    queryKey: ['company-sectors'],
    queryFn: getCompanySectors,
  });

  const sectorNameByCode = new Map(mergeDefaultCompanySectors(sectors).map((sector) => [sector.code, sector.name]));

  function sectorName(code: string) {
    return sectorNameByCode.get(code) ?? t(`sector.${code}`, { defaultValue: code });
  }

  const filtered: CompanyDTO[] = (data ?? []).filter((c) =>
    c.name.toLowerCase().includes(search.toLowerCase())
  );

  const sorted = [...filtered].sort((a, b) => b.internshipCount - a.internshipCount);

  return (
    <div className="mx-auto max-w-5xl space-y-6 pb-16">

      {/* Search */}
      <div className="relative max-w-sm">
        <Search size={15} className="absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" />
        <input
          type="text"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder={t('search')}
          className="w-full rounded-control border border-border bg-surface pl-9 pr-4 py-2 text-body-sm text-text-primary focus:outline-none focus:ring-1 focus:ring-primary"
        />
      </div>

      {/* Loading */}
      {isLoading && (
        <div className="rounded-card bg-card border border-border shadow-card p-12 text-center">
          <p className="text-body-sm text-text-muted">{t('loading')}</p>
        </div>
      )}

      {/* Error */}
      {isError && (
        <div className="rounded-card bg-danger-subtle border border-danger/20 p-6 flex items-start gap-3">
          <AlertTriangle size={18} className="shrink-0 text-danger mt-0.5" />
          <p className="text-body-sm text-text-primary">
            {(error as Error)?.message ?? t('error')}
          </p>
        </div>
      )}

      {/* Table */}
      {!isLoading && !isError && (
        <div className="rounded-card bg-card border border-border shadow-card overflow-hidden">
          {sorted.length === 0 ? (
            <div className="p-12 text-center">
              <Building2 size={36} className="mx-auto text-text-muted mb-3" />
              <p className="text-body-sm text-text-muted">{t('empty')}</p>
            </div>
          ) : (
            <table className="w-full text-body-sm">
              <thead>
                <tr className="border-b border-border bg-surface">
                  {(['table.company', 'table.sector', 'table.activeInterns'] as const).map((key) => (
                    <th key={key} className="text-left px-6 py-3 text-caption font-medium text-text-muted uppercase tracking-wide">
                      {t(key)}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {sorted.map((co) => (
                  <tr key={co.id} className="border-b border-border/50 hover:bg-card-hover transition-colors">
                    <td className="px-6 py-4">
                      <button
                        type="button"
                        onClick={() => navigate(`/coordinator/companies/${co.id}`, { state: { companyName: co.name } })}
                        className="group flex items-center gap-3 rounded-control text-left transition-colors focus:outline-none focus:shadow-focus"
                      >
                        <span className="w-9 h-9 rounded-lg bg-primary-subtle text-primary text-caption font-bold flex items-center justify-center flex-shrink-0">
                          {companyAbbr(co.name)}
                        </span>
                        <p className="font-medium text-text-primary group-hover:text-primary">{co.name}</p>
                      </button>
                    </td>
                    <td className="px-6 py-4">
                      {co.sector ? (
                        <span className={`text-caption px-2.5 py-0.5 rounded-full font-semibold ${sectorClass(co.sector)}`}>
                          {sectorName(co.sector)}
                        </span>
                      ) : (
                        <span className="text-text-muted">—</span>
                      )}
                    </td>
                    <td className="px-6 py-4">
                      {co.internshipCount > 0 ? (
                        <span className="font-semibold text-text-primary">{co.internshipCount}</span>
                      ) : (
                        <span className="text-caption text-text-muted">{t('noInterns')}</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </div>
  );
}
