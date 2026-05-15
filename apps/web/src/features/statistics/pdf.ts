import type { InternshipStatisticsResponse } from './types';
import type { CompanyDTO } from '../company/types';

const STATUS_LABELS: Record<string, string> = {
  APPROVED: 'Onaylanan',
  COMPLETED: 'Tamamlanan',
  REJECTED: 'Reddedilen',
  UNDER_REVIEW: 'İncelemede',
  REVISION_REQUIRED: 'Revizyon Gerekli',
  RULE_CHECK_FAILED: 'Kural Kontrolü Başarısız',
  SUBMITTED: 'Gönderildi',
  WAITING_COMPANY_CONFIRMATION: 'Şirket Onayı Bekleniyor',
  WAITING_DOCUMENTS: 'Belgeler Bekleniyor',
  DRAFT: 'Taslak',
  INVALIDATED: 'Geçersiz',
};

const SECTOR_LABELS: Record<string, string> = {
  TECHNOLOGY: 'Teknoloji',
  AEROSPACE: 'Havacılık',
  DEFENSE: 'Savunma',
  SOFTWARE: 'Yazılım',
  FINANCE: 'Finans',
  HEALTHCARE: 'Sağlık',
  ENERGY: 'Enerji',
  MANUFACTURING: 'Üretim',
};

function fmt(n: number): string {
  return n.toString();
}

function companyAbbr(name: string): string {
  const words = name.trim().split(/\s+/);
  return words.length >= 2 ? (words[0][0] + words[1][0]).toUpperCase() : name.slice(0, 2).toUpperCase();
}

function statusColor(rate: number): string {
  if (rate >= 80) return '#16a34a';
  if (rate >= 60) return '#d97706';
  return '#dc2626';
}

function buildHtml(
  data: InternshipStatisticsResponse,
  companies: CompanyDTO[],
): string {
  const today = new Date().toLocaleDateString('tr-TR', {
    day: 'numeric', month: 'long', year: 'numeric',
  });

  const activeTotal = data.total - data.draftCount;
  const violationRate = data.total
    ? Math.round((data.internshipsWithViolations / data.total) * 100)
    : 0;

  const statusRows = [...data.statusBreakdown]
    .filter((s) => s.status !== 'DRAFT')
    .sort((a, b) => b.count - a.count)
    .map(
      (s) => `
      <tr>
        <td>${STATUS_LABELS[s.status] ?? s.status}</td>
        <td class="center">${fmt(s.count)}</td>
        <td class="center">
          <div class="bar-wrap">
            <div class="bar" style="width:${Math.round((s.count / data.total) * 100)}%"></div>
          </div>
        </td>
      </tr>`,
    )
    .join('');

  const courseRows = [...data.courseCodeBreakdown]
    .sort((a, b) => b.count - a.count)
    .map(
      (c) => `
      <tr>
        <td>${c.courseCode}</td>
        <td class="center">${fmt(c.count)}</td>
        <td class="center">${data.total ? Math.round((c.count / data.total) * 100) : 0}%</td>
      </tr>`,
    )
    .join('');

  const companyRows = [...companies]
    .sort((a, b) => b.internshipCount - a.internshipCount)
    .slice(0, 8)
    .map(
      (co) => `
      <tr>
        <td>
          <span class="abbr">${companyAbbr(co.name)}</span>
          ${co.name}
        </td>
        <td>${co.sector ? (SECTOR_LABELS[co.sector] ?? co.sector) : '—'}</td>
        <td class="center">${fmt(co.internshipCount)}</td>
      </tr>`,
    )
    .join('');

  return `<!DOCTYPE html>
<html lang="tr">
<head>
  <meta charset="UTF-8" />
  <title>Staj İstatistikleri Raporu</title>
  <style>
    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

    body {
      font-family: 'Segoe UI', Helvetica, Arial, sans-serif;
      font-size: 11px;
      color: #1e293b;
      background: #fff;
      padding: 32px 40px;
    }

    /* ── Header ───────────────────────────────── */
    .header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      border-bottom: 2px solid #3830a1;
      padding-bottom: 14px;
      margin-bottom: 24px;
    }
    .header-left h1 {
      font-size: 20px;
      font-weight: 700;
      color: #3830a1;
      letter-spacing: -0.3px;
    }
    .header-left p {
      margin-top: 3px;
      color: #64748b;
      font-size: 10px;
    }
    .header-right {
      text-align: right;
      color: #64748b;
      font-size: 10px;
      line-height: 1.6;
    }

    /* ── Metric cards ─────────────────────────── */
    .metrics {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 12px;
      margin-bottom: 28px;
    }
    .metric-card {
      border: 1px solid #e2e8f0;
      border-radius: 8px;
      padding: 12px 14px;
      background: #f8fafc;
    }
    .metric-card .label {
      font-size: 9px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.6px;
      color: #94a3b8;
      margin-bottom: 6px;
    }
    .metric-card .value {
      font-size: 26px;
      font-weight: 700;
      line-height: 1;
    }
    .metric-card .sub {
      font-size: 9px;
      color: #94a3b8;
      margin-top: 4px;
    }
    .metric-card.accent { background: #ede9fe; border-color: #a78bfa; }
    .metric-card.accent .value { color: #3830a1; }

    /* ── Section title ────────────────────────── */
    .section-title {
      font-size: 12px;
      font-weight: 700;
      color: #1e293b;
      margin-bottom: 8px;
      padding-bottom: 5px;
      border-bottom: 1px solid #e2e8f0;
      display: flex;
      align-items: center;
      gap: 6px;
    }
    .section-title::before {
      content: '';
      display: inline-block;
      width: 3px;
      height: 14px;
      background: #3830a1;
      border-radius: 2px;
    }

    /* ── Tables ───────────────────────────────── */
    .grid-2 {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 20px;
      margin-bottom: 24px;
    }

    table {
      width: 100%;
      border-collapse: collapse;
      font-size: 10px;
    }
    thead tr {
      background: #f1f5f9;
    }
    thead th {
      text-align: left;
      padding: 6px 10px;
      font-size: 9px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      color: #64748b;
    }
    tbody tr:nth-child(even) { background: #f8fafc; }
    tbody tr:hover { background: #f1f5f9; }
    td {
      padding: 6px 10px;
      border-bottom: 1px solid #f1f5f9;
      color: #334155;
    }
    td.center { text-align: center; }

    /* ── Bar in table ─────────────────────────── */
    .bar-wrap {
      width: 80px;
      height: 6px;
      background: #e2e8f0;
      border-radius: 3px;
      margin: 0 auto;
      overflow: hidden;
    }
    .bar {
      height: 100%;
      background: #3830a1;
      border-radius: 3px;
      min-width: 2px;
    }

    /* ── Company abbr badge ───────────────────── */
    .abbr {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 22px;
      height: 22px;
      border-radius: 5px;
      background: #ede9fe;
      color: #3830a1;
      font-size: 8px;
      font-weight: 700;
      margin-right: 6px;
      vertical-align: middle;
    }

    /* ── Compliance section ───────────────────── */
    .compliance-row {
      display: flex;
      gap: 20px;
      margin-bottom: 24px;
    }
    .compliance-card {
      flex: 1;
      border: 1px solid #e2e8f0;
      border-radius: 8px;
      padding: 14px 16px;
      background: #f8fafc;
    }
    .compliance-card .big {
      font-size: 32px;
      font-weight: 700;
      line-height: 1;
    }
    .compliance-card .clabel {
      font-size: 9px;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      color: #94a3b8;
      margin-bottom: 5px;
    }

    /* ── Footer ───────────────────────────────── */
    .footer {
      margin-top: 32px;
      padding-top: 10px;
      border-top: 1px solid #e2e8f0;
      display: flex;
      justify-content: space-between;
      color: #94a3b8;
      font-size: 9px;
    }

    @media print {
      body { padding: 16px 20px; }
      @page { margin: 1cm; size: A4; }
    }
  </style>
</head>
<body>

  <!-- Header -->
  <div class="header">
    <div class="header-left">
      <h1>Staj İstatistikleri Raporu</h1>
      <p>Mevcut dönem için performans metrikleri ve durum dağılımı</p>
    </div>
    <div class="header-right">
      <strong>Oluşturulma tarihi</strong><br/>
      ${today}<br/>
      IWMS – Koordinatör Paneli
    </div>
  </div>

  <!-- Metric Cards -->
  <div class="metrics">
    <div class="metric-card accent">
      <div class="label">Genel Başarı Oranı</div>
      <div class="value" style="color:${statusColor(data.approvalRate)}">${data.approvalRate}%</div>
      <div class="sub">${fmt(data.approvedCount)} onaylı / ${fmt(data.total)} toplam</div>
    </div>
    <div class="metric-card">
      <div class="label">Aktif Staj Sayısı</div>
      <div class="value" style="color:#3830a1">${fmt(activeTotal)}</div>
      <div class="sub">Toplam: ${fmt(data.total)} (${fmt(data.draftCount)} taslak hariç)</div>
    </div>
    <div class="metric-card">
      <div class="label">Uyumluluk Skoru</div>
      <div class="value" style="color:${statusColor(data.complianceScore)}">${data.complianceScore}%</div>
      <div class="sub">${fmt(data.total - data.internshipsWithViolations)} ihlalsiz başvuru</div>
    </div>
    <div class="metric-card">
      <div class="label">İhlal Oranı</div>
      <div class="value" style="color:${violationRate > 20 ? '#d97706' : '#16a34a'}">${violationRate}%</div>
      <div class="sub">${fmt(data.internshipsWithViolations)} ihlalli / ${fmt(data.totalRuleViolations)} toplam ihlal</div>
    </div>
  </div>

  <!-- Status + Course breakdown -->
  <div class="grid-2">
    <div>
      <div class="section-title">Durum Dağılımı</div>
      <table>
        <thead>
          <tr>
            <th>Durum</th>
            <th class="center">Sayı</th>
            <th class="center">Dağılım</th>
          </tr>
        </thead>
        <tbody>${statusRows}</tbody>
      </table>
    </div>
    <div>
      <div class="section-title">Ders Kodu Dağılımı</div>
      <table>
        <thead>
          <tr>
            <th>Ders Kodu</th>
            <th class="center">Sayı</th>
            <th class="center">Oran</th>
          </tr>
        </thead>
        <tbody>${courseRows}</tbody>
      </table>
    </div>
  </div>

  <!-- Compliance detail -->
  <div class="section-title">Uyumluluk Detayı</div>
  <div class="compliance-row" style="margin-top:10px">
    <div class="compliance-card">
      <div class="clabel">İhlalsiz Başvuru</div>
      <div class="big" style="color:#16a34a">${fmt(data.total - data.internshipsWithViolations)}</div>
    </div>
    <div class="compliance-card">
      <div class="clabel">İncelemede</div>
      <div class="big" style="color:#d97706">${fmt(data.underReviewCount)}</div>
    </div>
    <div class="compliance-card">
      <div class="clabel">Toplam Kural İhlali</div>
      <div class="big" style="color:#dc2626">${fmt(data.totalRuleViolations)}</div>
    </div>
    <div class="compliance-card">
      <div class="clabel">Tamamlanan</div>
      <div class="big" style="color:#3830a1">${fmt(data.completedCount)}</div>
    </div>
  </div>

  ${
    companies.length > 0
      ? `
  <!-- Top companies -->
  <div class="section-title">En Fazla Stajyer Kabul Eden Şirketler</div>
  <table style="margin-top:10px">
    <thead>
      <tr>
        <th>Şirket</th>
        <th>Sektör</th>
        <th class="center">Stajyer Sayısı</th>
      </tr>
    </thead>
    <tbody>${companyRows}</tbody>
  </table>`
      : ''
  }

  <!-- Footer -->
  <div class="footer">
    <span>IWMS – Staj Yönetim Sistemi</span>
    <span>Bu rapor otomatik olarak oluşturulmuştur.</span>
  </div>

</body>
</html>`;
}

export function exportStatisticsToPdf(
  data: InternshipStatisticsResponse,
  companies: CompanyDTO[],
): void {
  const html = buildHtml(data, companies);
  const win = window.open('', '_blank', 'width=900,height=700');
  if (!win) return;
  win.document.write(html);
  win.document.close();
  win.focus();
  setTimeout(() => {
    win.print();
  }, 600);
}
