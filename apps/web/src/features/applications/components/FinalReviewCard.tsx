import { Briefcase, BookOpen } from 'lucide-react';
import type { InternshipDetailsResponse } from '../../../services/internshipApplications';

interface Props {
  data: InternshipDetailsResponse;
}

function Field({ label, value }: { label: string; value: string | number | null | undefined }) {
  return (
    <div>
      <p className="text-caption text-text-muted">{label}</p>
      <p className="mt-0.5 text-body-sm font-semibold text-text-primary">{value ?? '—'}</p>
    </div>
  );
}

export function FinalReviewCard({ data }: Props) {
  return (
    <div className="rounded-card bg-card p-card-padding shadow-card border border-border">
      <div className="flex items-center gap-3 mb-5">
        <div className="flex h-10 w-10 items-center justify-center rounded-control bg-primary-subtle text-primary">
          <Briefcase size={18} />
        </div>
        <h2 className="text-h3 text-text-primary">Internship Details</h2>
      </div>

      <div className="grid grid-cols-2 gap-x-6 gap-y-4 sm:grid-cols-3">
        <Field label="Course" value={data.courseCode} />
        <Field label="Title" value={data.title} />
        <Field
          label="Company ID"
          value={data.internshipId ? `#${data.internshipId}` : null}
        />
        <Field label="Start Date" value={data.startDate} />
        <Field label="End Date" value={data.endDate} />
        <Field label="Working Days" value={data.workingDays} />
        <Field label="Supervisor Email" value={data.supervisorEmail} />
        <Field label="Supervisor Name" value={data.supervisorName} />
        <Field label="Company Name" value={data.companyName} />
      </div>

      <div className="mt-5 flex items-center gap-2 rounded-control bg-surface px-4 py-3">
        <BookOpen size={14} className="text-text-muted shrink-0" />
        <p className="text-caption text-text-muted">
          Status:{' '}
          <span className="font-semibold text-text-primary">{data.status}</span>
        </p>
      </div>
    </div>
  );
}
