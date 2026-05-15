import { useState } from 'react';
import type { FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { updateDeadline } from '../../../services/internshipPeriod';
import type { InternshipPeriod, UpdateDeadlineRequest } from '../../../types/internship';

export interface EditFormProps {
  period: InternshipPeriod;
  onUpdated: (p: InternshipPeriod) => void;
  onCancel: () => void;
}

export function EditDeadlineForm({ period, onUpdated, onCancel }: EditFormProps) {
  const { t } = useTranslation('deadlines');
  const [form, setForm] = useState<UpdateDeadlineRequest>({
    submissionStartDate: period.submissionStartDate,
    submissionDeadline: period.submissionDeadline,
    description: period.description ?? '',
  });
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const updated = await updateDeadline(period.id, form);
      onUpdated(updated);
    } catch (err) {
      setError(err instanceof Error ? err.message : t('editForm.error'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="mt-3 space-y-3 rounded-lg border border-border bg-surface p-4">
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-xs text-red-700">
          {error}
        </div>
      )}
      <div className="grid grid-cols-2 gap-3">
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('editForm.submissionOpens')}
          </label>
          <input
            type="date"
            value={form.submissionStartDate}
            onChange={(e) => setForm({ ...form, submissionStartDate: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-card px-3 py-1.5 text-sm focus:border-primary focus:outline-none"
          />
        </div>
        <div>
          <label className="mb-1 block text-xs font-medium text-text-secondary">
            {t('editForm.submissionDeadline')}
          </label>
          <input
            type="date"
            value={form.submissionDeadline}
            onChange={(e) => setForm({ ...form, submissionDeadline: e.target.value })}
            required
            className="w-full rounded-lg border border-border bg-card px-3 py-1.5 text-sm focus:border-primary focus:outline-none"
          />
        </div>
      </div>
      <div>
        <label className="mb-1 block text-xs font-medium text-text-secondary">
          {t('editForm.description')}
        </label>
        <input
          type="text"
          value={form.description ?? ''}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
          className="w-full rounded-lg border border-border bg-card px-3 py-1.5 text-sm focus:border-primary focus:outline-none"
        />
      </div>
      <div className="flex justify-end gap-2">
        <button
          type="button"
          onClick={onCancel}
          className="rounded-lg border border-border px-3 py-1.5 text-xs font-medium text-text-secondary hover:bg-card"
        >
          {t('editForm.cancel')}
        </button>
        <button
          type="submit"
          disabled={loading}
          className="rounded-lg bg-primary px-3 py-1.5 text-xs font-medium text-white hover:bg-primary/90 disabled:opacity-60"
        >
          {loading ? t('editForm.submitting') : t('editForm.submit')}
        </button>
      </div>
    </form>
  );
}
