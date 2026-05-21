import { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { FileText, Upload, Check, AlertTriangle, Trash2 } from 'lucide-react';
import { InputField } from '../../../components/InputField';
import { Button } from '../../../components/Button';
import {
  getInternshipDetails,
  updateInternshipDetails,
  uploadInternshipDocument,
  openInternshipDocument,
  deleteInternshipDocument,
  type InternshipDetailsResponse,
} from '../../../services/internshipApplications';

const MAX_MB = 20;
const MAX_BYTES = MAX_MB * 1024 * 1024;

function isPdf(file: File) {
  return file.type === 'application/pdf' || file.name.toLowerCase().endsWith('.pdf');
}

function calculateWeekdays(startStr: string, endStr: string): number {
  if (!startStr || !endStr) return 0;
  const start = new Date(startStr);
  const end = new Date(endStr);
  if (isNaN(start.getTime()) || isNaN(end.getTime())) return 0;
  if (start > end) return 0;

  let count = 0;
  const cur = new Date(start);
  while (cur <= end) {
    const day = cur.getDay();
    if (day !== 0 && day !== 6) { // Not Sunday (0) and not Saturday (6)
      count++;
    }
    cur.setDate(cur.getDate() + 1);
  }
  return count;
}

export function StudentInternshipReportUploadPage() {
  const { t } = useTranslation(['applications']);
  const navigate = useNavigate();
  const [data, setData] = useState<InternshipDetailsResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const [disclaimerAccepted, setDisclaimerAccepted] = useState(false);
  const [reportEnglish, setReportEnglish] = useState(false);

  const isSubmitted = data ? (data.status !== 'DRAFT' && data.status !== 'RULE_CHECK_FAILED') : false;

  const [title, setTitle] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [workingDays, setWorkingDays] = useState<number | ''>('');
  const [supervisorEmail, setSupervisorEmail] = useState('');
  const [supervisorName, setSupervisorName] = useState('');
  const [companyName, setCompanyName] = useState('');

  const reportInputRef = useRef<HTMLInputElement | null>(null);
  const resultInputRef = useRef<HTMLInputElement | null>(null);

  const internshipId = useMemo(() => {
    const raw = localStorage.getItem('internshipApplications.activeInternshipId');
    return raw ? Number(raw) : null;
  }, []);

  useEffect(() => {
    if (!internshipId) {
      setLoading(false);
      setError('internshipNotFound');
      setTimeout(() => {
        navigate('/student/applications', { replace: true });
      }, 1200);
      return;
    }

    setLoading(true);
    getInternshipDetails(internshipId)
      .then((res) => {
        setData(res);
        setTitle(res.title ?? '');
        setStartDate(res.startDate ?? '');
        setEndDate(res.endDate ?? '');
        setWorkingDays(res.workingDays ?? '');
        setSupervisorEmail(res.supervisorEmail ?? '');
        setSupervisorName(res.supervisorName ?? '');
        setCompanyName(res.companyName ?? '');
      })
      .catch((e) => setError(String(e?.message ?? 'serverError')))
      .finally(() => setLoading(false));
  }, [internshipId, navigate]);

  useEffect(() => {
    if (startDate && endDate) {
      const weekdays = calculateWeekdays(startDate, endDate);
      setWorkingDays(weekdays);
    } else {
      setWorkingDays('');
    }
  }, [startDate, endDate]);

  async function saveProgress() {
    if (!internshipId) return;

    setSaving(true);
    setError(null);
    setSuccess(null);
    try {
      const wd = typeof workingDays === 'string' ? Number(workingDays) : workingDays;
      if (!title.trim() || !startDate || !endDate || !wd || !supervisorEmail.trim() || !supervisorName.trim() || !companyName.trim()) {
        setError('internshipDetailsIncomplete');
        return;
      }
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(supervisorEmail)) {
        setError('invalidEmailFormat');
        return;
      }
      if (wd < 20) {
        setError('workingDaysMin20');
        return;
      }
      if (startDate > endDate) {
        setError('invalidDateRange');
        return;
      }
      const res = await updateInternshipDetails(internshipId, {
        title,
        startDate,
        endDate,
        workingDays: wd,
        supervisorEmail,
        supervisorName,
        companyName,
      });
      setData(res);
      setSuccess('progressSavedSuccessfully');
      setTimeout(() => {
        setSuccess(null);
      }, 4000);
    } catch (e: unknown) {
      setError(String((e as { message?: unknown })?.message ?? 'serverError'));
    } finally {
      setSaving(false);
    }
  }

  async function handleUpload(type: 'REPORT' | 'RESULT', file: File) {
    if (!internshipId) return;
    if (!isPdf(file)) {
      setError('invalidFileFormat');
      return;
    }
    if (file.size > MAX_BYTES) {
      setError('fileTooLarge');
      return;
    }

    setError(null);
    setSuccess(null);
    try {
      const res = await uploadInternshipDocument(internshipId, type, file);
      setData(res);
    } catch (e: unknown) {
      setError(String((e as { message?: unknown })?.message ?? 'serverError'));
    }
  }

  async function nextStep() {
    if (!internshipId) return;
    if (!data) return;
    if (data.deadlinePassed) return;

    setSubmitting(true);
    setError(null);
    setSuccess(null);
    try {
      const wd = typeof workingDays === 'string' ? Number(workingDays) : workingDays;
      if (!title.trim() || !startDate || !endDate || !wd || !supervisorEmail.trim() || !supervisorName.trim() || !companyName.trim()) {
        setError('internshipDetailsIncomplete');
        return;
      }
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(supervisorEmail)) {
        setError('invalidEmailFormat');
        return;
      }
      if (wd < 20) {
        setError('workingDaysMin20');
        return;
      }
      if (startDate > endDate) {
        setError('invalidDateRange');
        return;
      }
      // Keep backend state in sync before final submit.
      await updateInternshipDetails(internshipId, {
        title,
        startDate,
        endDate,
        workingDays: wd,
        supervisorEmail,
        supervisorName,
        companyName,
      });

      navigate('/student/applications/review');
    } catch (e: unknown) {
      setError(String((e as { message?: unknown })?.message ?? 'serverError'));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto max-w-5xl space-y-8 pb-16">
      {/* Stepper */}
      <section className="pt-2">
        <div className="mx-auto max-w-3xl">
          <div className="relative flex items-center justify-between">
            <div className="absolute left-0 top-1/2 h-px w-full -translate-y-1/2 bg-surface" />

            <div className="relative flex flex-col items-center gap-2">
              <div className="flex h-10 w-10 items-center justify-center rounded-badge bg-primary text-white shadow-card">
                <Check size={16} />
              </div>
              <span className="text-micro text-text-muted">{t('applications:steps.selection')}</span>
            </div>

            <div className="relative flex flex-col items-center gap-2">
              <div className="flex h-12 w-12 items-center justify-center rounded-badge bg-primary text-white shadow-card ring-4 ring-primary-muted">
                2
              </div>
              <span className="text-micro text-primary">{t('applications:reportUpload.stepLabel')}</span>
            </div>

            <div className="relative flex flex-col items-center gap-2">
              <div className="flex h-10 w-10 items-center justify-center rounded-badge bg-surface text-text-muted shadow-sm">
                3
              </div>
              <span className="text-micro text-text-muted">{t('applications:steps.review')}</span>
            </div>
          </div>
        </div>
      </section>

      <header className="space-y-2">
        <h1 className="text-h1 text-primary">{t('applications:reportUpload.pageTitle')}</h1>
        <p className="text-body-sm text-text-secondary">
          {t('applications:reportUpload.subtitle')}
        </p>
      </header>

      {loading && (
        <div className="rounded-card bg-card p-card-padding shadow-card">
          <p className="text-body-sm text-text-secondary">Loading...</p>
        </div>
      )}

      {data?.deadlinePassed && (
        <div className="rounded-card bg-warning-subtle p-card-padding">
          <p className="text-body-sm font-semibold text-text-primary">
            {t('applications:reportUpload.deadline.passedTitle')}
          </p>
          <p className="mt-1 text-body-sm text-text-secondary">
            {t('applications:reportUpload.deadline.passedText')}
          </p>
        </div>
      )}

      {error && (
        <div className="rounded-card bg-danger-subtle p-card-padding">
          <div className="flex items-start gap-3">
            <AlertTriangle size={18} className="mt-0.5 text-danger" />
            <p className="text-body-sm text-text-primary">
              {error.startsWith('applications:') ? t(error) : t(`applications:errors.${error}`, error)}
            </p>
          </div>
        </div>
      )}

      {success && (
        <div className="rounded-card bg-success-subtle p-card-padding border border-success-border animate-fade-in">
          <div className="flex items-start gap-3 animate-pulse-subtle">
            <Check size={18} className="mt-0.5 text-success-fg" />
            <p className="text-body-sm font-medium text-success-fg">
              {t('reportUpload.status.progressSaved', 'Progress saved successfully!')}
            </p>
          </div>
        </div>
      )}

      {/* Internship info form */}
      <section className="rounded-card bg-card p-card-padding shadow-card">
        <div className="mb-5">
          <h2 className="text-h3 text-text-primary">{t('applications:reportUpload.internshipInfoTitle')}</h2>
          <p className="mt-1 text-body-sm text-text-secondary">{t('applications:reportUpload.internshipInfoSubtitle')}</p>
        </div>

        <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
          <InputField
            label={t('applications:reportUpload.fields.title')}
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="e.g., Software Engineering Internship"
            disabled={data?.deadlinePassed || isSubmitted}
          />
          <div className="flex flex-col gap-2">
            <span className="text-body-sm font-semibold text-text-secondary">
              {t('applications:reportUpload.fields.workingDays')}
            </span>
            <div className="flex h-[42px] items-center justify-between rounded-control border border-border bg-surface px-4 shadow-sm select-none">
              <span className="text-body-sm font-medium text-text-primary">
                {startDate && endDate ? `${workingDays} Days` : 'Please select dates'}
              </span>
              <span className={[
                'rounded-badge px-2 py-0.5 text-micro font-bold',
                workingDays && workingDays >= 20 ? 'bg-success-subtle text-success-fg' : 'bg-danger-subtle text-danger-fg'
              ].join(' ')}>
                {workingDays && workingDays >= 20 ? 'Valid' : 'Min 20 days required'}
              </span>
            </div>
          </div>
          <InputField
            label={t('applications:reportUpload.fields.startDate')}
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            type="date"
            disabled={data?.deadlinePassed || isSubmitted}
          />
          <InputField
            label={t('applications:reportUpload.fields.endDate')}
            value={endDate}
            onChange={(e) => setEndDate(e.target.value)}
            type="date"
            disabled={data?.deadlinePassed || isSubmitted}
          />
          <InputField
            label="Supervisor Email"
            value={supervisorEmail}
            onChange={(e) => setSupervisorEmail(e.target.value)}
            type="email"
            placeholder="e.g., supervisor@company.com"
            disabled={data?.deadlinePassed || isSubmitted}
          />
          <InputField
            label="Supervisor Name"
            value={supervisorName}
            onChange={(e) => setSupervisorName(e.target.value)}
            placeholder="e.g., John Doe"
            disabled={data?.deadlinePassed || isSubmitted}
          />
          <InputField
            label="Company Name"
            value={companyName}
            onChange={(e) => setCompanyName(e.target.value)}
            placeholder="e.g., Acme Corporation"
            disabled={data?.deadlinePassed || isSubmitted}
          />
        </div>

        <div className="mt-6 flex items-center justify-end gap-3">
          <Button
            type="button"
            variant="secondary"
            onClick={saveProgress}
            loading={saving}
            disabled={data?.deadlinePassed || isSubmitted || submitting}
          >
            {t('applications:reportUpload.actions.saveProgress')}
          </Button>
        </div>
      </section>

      {/* Upload cards */}
      <section className="grid grid-cols-1 gap-6">
        {/* Report */}
        <div className="rounded-card bg-surface p-card-padding shadow-card">
          <div className="flex items-start justify-between gap-4">
            <div className="flex items-start gap-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-control bg-primary-subtle text-primary">
                <FileText size={20} />
              </div>
              <div>
                <h3 className="text-h3 text-text-primary">{t('applications:reportUpload.cards.report.title')}</h3>
                <p className="mt-1 text-body-sm text-text-secondary">{t('applications:reportUpload.cards.report.desc')}</p>
              </div>
            </div>
            <span className={[
              'rounded-badge px-2 py-1 text-micro',
              data?.reportUploaded ? 'bg-success-subtle text-success-fg' : 'bg-danger-subtle text-danger-fg',
            ].join(' ')}>
              {data?.reportUploaded ? t('applications:reportUpload.status.uploaded') : t('applications:reportUpload.status.missing')}
            </span>
          </div>
          {data?.reportUploaded && data.reportFileName && (
            <div className="mt-3 flex items-center justify-between gap-3">
              <p className="text-caption text-text-secondary truncate">
                {t('applications:reportUpload.status.fileLabel', { name: data.reportFileName })}
              </p>
              <div className="flex shrink-0 items-center gap-3">
                <button
                  type="button"
                  onClick={() => internshipId && void openInternshipDocument(internshipId, 'REPORT')}
                  className="text-caption font-semibold text-primary hover:underline"
                >
                  {t('applications:reportUpload.status.viewFile')}
                </button>
                {!data.deadlinePassed && !isSubmitted && (
                  <button
                    type="button"
                    onClick={() => internshipId && deleteInternshipDocument(internshipId, 'REPORT').then(setData)}
                    className="text-danger hover:text-danger/80"
                    title={t('applications:reportUpload.status.deleteFile')}
                  >
                    <Trash2 size={14} />
                  </button>
                )}
              </div>
            </div>
          )}

          <div
            role="button"
            tabIndex={0}
            onClick={() => reportInputRef.current?.click()}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') reportInputRef.current?.click();
            }}
            onDragOver={(e) => e.preventDefault()}
            onDrop={(e) => {
              e.preventDefault();
              const f = e.dataTransfer.files?.[0];
              if (f) void handleUpload('REPORT', f);
            }}
            className={[
              'mt-6 flex cursor-pointer flex-col items-center justify-center rounded-card bg-card p-6 text-center shadow-sm',
              'border border-border border-dashed hover:shadow-md',
              data?.deadlinePassed || isSubmitted ? 'pointer-events-none opacity-60' : '',
            ].join(' ')}
          >
            <Upload size={18} className="text-text-muted" />
            <p className="mt-2 text-body-sm text-text-secondary">
              <span className="font-semibold text-primary">{t('applications:reportUpload.dropzone.hint')}</span>
            </p>
            <p className="mt-1 text-caption text-text-muted">{t('applications:reportUpload.dropzone.pdfOnly')}</p>
            <input
              ref={reportInputRef}
              type="file"
              accept="application/pdf,.pdf"
              className="hidden"
              onChange={(e) => {
                const f = e.target.files?.[0];
                if (f) void handleUpload('REPORT', f);
              }}
              disabled={data?.deadlinePassed}
            />
          </div>

          <div className="mt-5">
            <Button
              type="button"
              variant="secondary"
              fullWidth
              onClick={() => reportInputRef.current?.click()}
              disabled={data?.deadlinePassed}
            >
              {t('applications:reportUpload.cards.report.button')}
            </Button>
          </div>
        </div>

        {/* Result Document */}
        <div className="rounded-card bg-surface p-card-padding shadow-card">
          <div className="flex items-start justify-between gap-4">
            <div className="flex items-start gap-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-control bg-primary-subtle text-primary">
                <FileText size={20} />
              </div>
              <div>
                <h3 className="text-h3 text-text-primary">{t('applications:reportUpload.cards.result.title')}</h3>
                <p className="mt-1 text-body-sm text-text-secondary">{t('applications:reportUpload.cards.result.desc')}</p>
              </div>
            </div>
            <span className={[
              'rounded-badge px-2 py-1 text-micro',
              data?.resultUploaded ? 'bg-success-subtle text-success-fg' : 'bg-danger-subtle text-danger-fg',
            ].join(' ')}>
              {data?.resultUploaded ? t('applications:reportUpload.status.uploaded') : t('applications:reportUpload.status.missing')}
            </span>
          </div>
          {data?.resultUploaded && data.resultFileName && (
            <div className="mt-3 flex items-center justify-between gap-3">
              <p className="text-caption text-text-secondary truncate">
                {t('applications:reportUpload.status.fileLabel', { name: data.resultFileName })}
              </p>
              <div className="flex shrink-0 items-center gap-3">
                <button
                  type="button"
                  onClick={() => internshipId && void openInternshipDocument(internshipId, 'RESULT')}
                  className="text-caption font-semibold text-primary hover:underline"
                >
                  {t('applications:reportUpload.status.viewFile')}
                </button>
                {!data.deadlinePassed && !isSubmitted && (
                  <button
                    type="button"
                    onClick={() => internshipId && deleteInternshipDocument(internshipId, 'RESULT').then(setData)}
                    className="text-danger hover:text-danger/80"
                    title={t('applications:reportUpload.status.deleteFile')}
                  >
                    <Trash2 size={14} />
                  </button>
                )}
              </div>
            </div>
          )}

          <div
            role="button"
            tabIndex={0}
            onClick={() => resultInputRef.current?.click()}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') resultInputRef.current?.click();
            }}
            onDragOver={(e) => e.preventDefault()}
            onDrop={(e) => {
              e.preventDefault();
              const f = e.dataTransfer.files?.[0];
              if (f) void handleUpload('RESULT', f);
            }}
            className={[
              'mt-6 flex cursor-pointer flex-col items-center justify-center rounded-card bg-card p-6 text-center shadow-sm',
              'border border-border border-dashed hover:shadow-md',
              data?.deadlinePassed || isSubmitted ? 'pointer-events-none opacity-60' : '',
            ].join(' ')}
          >
            <Upload size={18} className="text-text-muted" />
            <p className="mt-2 text-body-sm text-text-secondary">
              <span className="font-semibold text-primary">{t('applications:reportUpload.dropzone.hint')}</span>
            </p>
            <p className="mt-1 text-caption text-text-muted">{t('applications:reportUpload.dropzone.pdfOnly')}</p>
            <input
              ref={resultInputRef}
              type="file"
              accept="application/pdf,.pdf"
              className="hidden"
              onChange={(e) => {
                const f = e.target.files?.[0];
                if (f) void handleUpload('RESULT', f);
              }}
              disabled={data?.deadlinePassed}
            />
          </div>

          <div className="mt-5">
            <Button
              type="button"
              variant="secondary"
              fullWidth
              onClick={() => resultInputRef.current?.click()}
              disabled={data?.deadlinePassed}
            >
              {t('applications:reportUpload.cards.result.button')}
            </Button>
          </div>
        </div>
      </section>

      {/* Disclaimer */}
      <section className="rounded-card bg-surface p-card-padding shadow-card">
        <div className="flex items-start gap-4">
          <div className="mt-0.5 text-primary">
            <FileText size={22} />
          </div>
          <div className="min-w-0">
            <h3 className="text-h4 text-text-primary">{t('applications:reportUpload.disclaimer.title')}</h3>
            <p className="mt-2 text-body-sm text-text-secondary">{t('applications:reportUpload.disclaimer.text')}</p>

            <div className="mt-4 space-y-3">
              <label className="flex items-start gap-3">
                <input
                  type="checkbox"
                  className="mt-1 h-4 w-4 rounded-sm border-border text-primary focus:ring-0"
                  checked={disclaimerAccepted || isSubmitted}
                  onChange={(e) => !isSubmitted && setDisclaimerAccepted(e.target.checked)}
                  disabled={data?.deadlinePassed || isSubmitted}
                />
                <span className="text-body-sm text-text-primary">
                  {t('applications:reportUpload.disclaimer.accept')}
                </span>
              </label>

              <label className="flex items-start gap-3">
                <input
                  type="checkbox"
                  className="mt-1 h-4 w-4 rounded-sm border-border text-primary focus:ring-0"
                  checked={reportEnglish || isSubmitted}
                  onChange={(e) => !isSubmitted && setReportEnglish(e.target.checked)}
                  disabled={data?.deadlinePassed || isSubmitted}
                />
                <span className="text-body-sm text-text-primary">
                  {t('applications:reportUpload.disclaimer.englishConfirm')}
                </span>
              </label>
            </div>
          </div>
        </div>
      </section>

      <footer className="flex items-center justify-between pt-2">
        <Button
          type="button"
          variant="secondary"
          onClick={() => navigate('/student/applications')}
          disabled={saving || submitting}
        >
          {t('applications:reportUpload.actions.previous')}
        </Button>
        <Button
          type="button"
          variant="primary"
          onClick={nextStep}
          loading={submitting}
          disabled={
            !data ||
            (!isSubmitted && (
              data.deadlinePassed ||
              !data.reportUploaded ||
              !data.resultUploaded ||
              !title.trim() ||
              !startDate ||
              !endDate ||
              !workingDays ||
              Number(workingDays) < 20 ||
              startDate > endDate ||
              !supervisorEmail.trim() ||
              !supervisorName.trim() ||
              !companyName.trim() ||
              !disclaimerAccepted ||
              !reportEnglish
            ))
          }
        >
          {t('applications:reportUpload.actions.next')}
        </Button>
      </footer>
    </div>
  );
}

