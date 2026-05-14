import { useState } from 'react';
import type { FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { createPeriod } from '../../../services/internshipPeriod';
import type {
  InternshipPeriod,
  InternshipSemester,
  CreateInternshipPeriodRequest,
} from '../../../types/internship';

export interface CreateFormProps {
  onCreated: (p: InternshipPeriod) => void;
  onCancel: () => void;
}

export function CreatePeriodForm({ onCreated, onCancel }: CreateFormProps) {
  const { t } = useTranslation('deadlines');
  const [form, setForm] = useState<CreateInternshipPeriodRequest>({
    academicYear: '',
    semester: 'SPRING',
    submissionStartDate: '',
    submissionDeadline: '',
    description: '',
  });
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const created = await createPeriod(form);
      onCreated(created);
    } catch (err) {
      setError(err instanceof Error ? err.message : t('createForm.error'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {error}
        </div>
      )}

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.academicYear.label')} <span className="text-red-500">*</span>
          </label>
          <input
            type="text"
            placeholder={t('createForm.academicYear.placeholder')}
            value={form.academicYear}
            onChange={(e) => setForm({ ...form, academicYear: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary placeholder:text-text-muted focus:border-primary focus:outline-none"
          />
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.semester.label')} <span className="text-red-500">*</span>
          </label>
          <select
            value={form.semester}
            onChange={(e) => setForm({ ...form, semester: e.target.value as InternshipSemester })}
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary focus:border-primary focus:outline-none"
          >
            <option value="FALL">{t('semesters.FALL')}</option>
            <option value="SPRING">{t('semesters.SPRING')}</option>
            <option value="SUMMER">{t('semesters.SUMMER')}</option>
          </select>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.submissionOpens.label')} <span className="text-red-500">*</span>
          </label>
          <input
            type="date"
            value={form.submissionStartDate}
            onChange={(e) => setForm({ ...form, submissionStartDate: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary focus:border-primary focus:outline-none"
          />
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('createForm.submissionDeadline.label')} <span className="text-red-500">*</span>
          </label>
          <input
            type="date"
            value={form.submissionDeadline}
            onChange={(e) => setForm({ ...form, submissionDeadline: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary focus:border-primary focus:outline-none"
          />
        </div>
      </div>

      <div>
        <label className="mb-1 block text-xs font-medium text-text-secondary">
          {t('createForm.description.label')}
        </label>
        <textarea
          rows={2}
          placeholder={t('createForm.description.placeholder')}
          value={form.description ?? ''}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
          className="w-full rounded-lg border border-border bg-surface px-3 py-2 text-sm text-text-primary placeholder:text-text-muted focus:border-primary focus:outline-none"
        />
      </div>

      <div className="flex items-center justify-end gap-3">
        <button
          type="button"
          onClick={onCancel}
          className="rounded-lg border border-border px-4 py-2 text-sm font-medium text-text-secondary transition-colors hover:bg-surface"
        >
          {t('createForm.cancel')}
        </button>
        <button
          type="submit"
          disabled={loading}
          className="flex items-center gap-2 rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-primary/90 disabled:opacity-60"
        >
          {loading ? t('createForm.submitting') : t('createForm.submit')}
        </button>
      </div>
    </form>
  );
}
