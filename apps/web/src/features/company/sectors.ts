import type { CompanySectorDTO } from './types';

export const DEFAULT_COMPANY_SECTORS: CompanySectorDTO[] = [
  { id: -101, code: 'TECHNOLOGY', name: 'Teknoloji', active: true },
  { id: -102, code: 'SOFTWARE', name: 'Yazılım', active: true },
  { id: -103, code: 'AEROSPACE', name: 'Havacılık', active: true },
  { id: -104, code: 'DEFENSE', name: 'Savunma', active: true },
  { id: -105, code: 'FINANCE', name: 'Finans', active: true },
  { id: -106, code: 'HEALTHCARE', name: 'Sağlık', active: true },
  { id: -107, code: 'ENERGY', name: 'Enerji', active: true },
  { id: -108, code: 'MANUFACTURING', name: 'Üretim', active: true },
];

export function mergeDefaultCompanySectors(sectors: CompanySectorDTO[]): CompanySectorDTO[] {
  const byCode = new Map<string, CompanySectorDTO>();
  for (const sector of DEFAULT_COMPANY_SECTORS) {
    byCode.set(sector.code, sector);
  }
  for (const sector of sectors) {
    byCode.set(sector.code, sector);
  }
  return [...byCode.values()].sort((a, b) => a.name.localeCompare(b.name, 'tr'));
}
