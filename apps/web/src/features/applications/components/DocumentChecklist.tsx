import { FileText, CheckCircle, XCircle } from 'lucide-react';
import type { InternshipDetailsResponse } from '../../../services/internshipApplications';

interface Props {
  data: InternshipDetailsResponse;
  onView: (type: 'REPORT' | 'RESULT') => void;
}

function DocRow({
  label,
  uploaded,
  filename,
  onView,
}: {
  label: string;
  uploaded: boolean;
  filename: string | null;
  onView: () => void;
}) {
  return (
    <div className="flex items-center justify-between gap-4 rounded-control bg-surface px-4 py-3">
      <div className="flex items-center gap-3 min-w-0">
        <FileText size={16} className={uploaded ? 'text-success' : 'text-text-muted'} />
        <div className="min-w-0">
          <p className="text-body-sm text-text-primary font-semibold">{label}</p>
          {filename && (
            <p className="text-caption text-text-muted truncate mt-0.5">{filename}</p>
          )}
        </div>
      </div>
      <div className="flex shrink-0 items-center gap-3">
        {uploaded ? (
          <>
            <CheckCircle size={16} className="text-success" />
            <button
              type="button"
              onClick={onView}
              className="text-caption font-semibold text-primary hover:underline"
            >
              View
            </button>
          </>
        ) : (
          <XCircle size={16} className="text-danger" />
        )}
      </div>
    </div>
  );
}

export function DocumentChecklist({ data, onView }: Props) {
  return (
    <div className="rounded-card bg-card p-card-padding shadow-card border border-border">
      <h2 className="text-h3 text-text-primary mb-4">Uploaded Documents</h2>
      <div className="space-y-3">
        <DocRow
          label="Internship Report"
          uploaded={data.reportUploaded}
          filename={data.reportFileName}
          onView={() => onView('REPORT')}
        />
        <DocRow
          label="Result / Assessment Document"
          uploaded={data.resultUploaded}
          filename={data.resultFileName}
          onView={() => onView('RESULT')}
        />
      </div>
    </div>
  );
}
