import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import * as XLSX from 'xlsx';
import {
    UploadCloud,
    FileSpreadsheet,
    AlertCircle,
    CheckCircle,
    X,
    FolderOpen,
    Download,
} from 'lucide-react';

import { importStudentsByExcel } from '../services/studentImportApi';
import type { BulkUploadError } from '../types/studentImport';
import { useAuth } from '../../../../features/auth/useAuth';
import { Button } from '../../../../components/Button';

type UploadStatus = 'idle' | 'selected' | 'loading' | 'success' | 'error';

export function BulkUserUploadPanel() {
    const { t } = useTranslation('studentImport');
    const { token } = useAuth();
    const inputRef = useRef<HTMLInputElement>(null);

    const [status, setStatus] = useState<UploadStatus>('idle');
    const [selectedFile, setSelectedFile] = useState<File | null>(null);
    const [isDragging, setIsDragging] = useState(false);
    const [importedCount, setImportedCount] = useState(0);
    const [validationErrors, setValidationErrors] = useState<BulkUploadError[]>([]);
    const [serverError, setServerError] = useState<string>('');
    const [formatError, setFormatError] = useState(false);

    const handleFile = (file: File) => {
        // case-insensitive .xlsx check + also accept by MIME type
        const isXlsx =
            file.name.toLowerCase().endsWith('.xlsx') ||
            file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet';

        if (!isXlsx) {
            setFormatError(true);
            setSelectedFile(null);
            setStatus('idle');
            return;
        }

        setFormatError(false);
        setSelectedFile(file);
        setStatus('selected');
        setValidationErrors([]);
        setServerError('');
    };

    const handleDragOver = (e: React.DragEvent) => {
        e.preventDefault();
        e.stopPropagation();
        setIsDragging(true);
    };

    const handleDragLeave = (e: React.DragEvent) => {
        e.preventDefault();
        e.stopPropagation();
        setIsDragging(false);
    };

    const handleDrop = (e: React.DragEvent) => {
        e.preventDefault();
        e.stopPropagation();
        setIsDragging(false);
        const file = e.dataTransfer.files[0];
        if (file) handleFile(file);
    };

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        if (file) handleFile(file);
        // Reset value so the same file can be re-selected after error
        e.target.value = '';
    };

    const handleBrowseClick = () => {
        inputRef.current?.click();
    };

    const handleRemoveFile = (e: React.MouseEvent) => {
        e.stopPropagation();
        setSelectedFile(null);
        setStatus('idle');
        setFormatError(false);
        setValidationErrors([]);
        setServerError('');
    };

    const handleUpload = async () => {
        if (!selectedFile) return;
        setStatus('loading');
        setServerError('');
        setValidationErrors([]);

        try {
            const result = await importStudentsByExcel(selectedFile, token ?? '');

            if (result.errors.length > 0) {
                setValidationErrors(result.errors);
                setImportedCount(result.importedCount);
                setStatus('error');
            } else {
                setImportedCount(result.importedCount);
                setStatus('success');
                setSelectedFile(null);
            }
        } catch {
            setServerError(t('upload.errorTitle'));
            setStatus('error');
        }
    };

    const handleDownloadSampleXlsx = (e: React.MouseEvent) => {
        e.stopPropagation();

        const rows = [
            {
                student_number: '22123456',
                first_name: 'Ahmet',
                last_name: 'Yılmaz',
                email: 'ahmet.yilmaz@hacettepe.edu.tr',
                department: 'Computer Engineering',
                class_year: 3,
                mandatory_internship_eligibility_status: 'ELIGIBLE',
            },
            {
                student_number: '22123457',
                first_name: 'Ayşe',
                last_name: 'Demir',
                email: 'ayse.demir@hacettepe.edu.tr',
                department: 'Computer Engineering',
                class_year: 4,
                mandatory_internship_eligibility_status: 'NOT_ELIGIBLE',
            },
        ];

        const worksheet = XLSX.utils.json_to_sheet(rows);

        worksheet['!cols'] = [
            { wch: 18 },
            { wch: 16 },
            { wch: 16 },
            { wch: 34 },
            { wch: 24 },
            { wch: 12 },
            { wch: 42 },
        ];

        const workbook = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(workbook, worksheet, 'Students');

        XLSX.writeFile(workbook, 'student-import-template.xlsx');
    };

    const handleReset = () => {
        setStatus('idle');
        setSelectedFile(null);
        setValidationErrors([]);
        setServerError('');
        setFormatError(false);
    };

    return (
        <div className="flex flex-col gap-5">
            {/* Description */}
            <div>
                <h3 className="text-h4 text-text-primary">{t('upload.title')}</h3>
                <p className="mt-1 text-body-sm text-text-secondary">{t('upload.description')}</p>
            </div>

            {/* ── Success ─────────────────────────────────────────────────────── */}
            {status === 'success' && (
                <div className="flex items-start gap-3 rounded-card border border-success-subtle bg-success-subtle p-4">
                    <CheckCircle size={18} className="mt-0.5 shrink-0 text-success" strokeWidth={2}/>
                    <div className="flex-1">
                        <p className="text-body-sm font-semibold text-text-primary">
                            {t('upload.successTitle')}
                        </p>
                        <p className="text-body-sm text-text-secondary">
                            {t('upload.successDesc', {count: importedCount})}
                        </p>
                    </div>
                </div>
            )}

            {/* ── Drop zone (shown unless success) ────────────────────────────── */}
            {status !== 'success' && (
                <>
                    {/* Hidden file input */}
                    <input
                        ref={inputRef}
                        type="file"
                        accept=".xlsx,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        className="hidden"
                        onChange={handleInputChange}
                        id="excel-file-input"
                    />

                    {selectedFile ? (
                        /* ── Selected state ─────────────────────────────── */
                        <div
                            className="flex items-center gap-4 rounded-card border border-primary bg-primary-subtle p-4">
                            <div
                                className="flex h-11 w-11 shrink-0 items-center justify-center rounded-card bg-primary/10">
                                <FileSpreadsheet
                                    size={22}
                                    className="text-primary"
                                    strokeWidth={1.75}
                                />
                            </div>
                            <div className="flex-1 min-w-0">
                                <p className="text-body-sm font-semibold text-text-primary truncate">
                                    {selectedFile.name}
                                </p>
                                <p className="text-caption text-text-muted">
                                    {(selectedFile.size / 1024).toFixed(1)} KB · {t('upload.selectedFile')}
                                </p>
                            </div>
                            <button
                                type="button"
                                onClick={handleRemoveFile}
                                aria-label="Remove file"
                                className="flex h-7 w-7 items-center justify-center rounded-control text-text-muted hover:bg-primary/20 hover:text-danger transition-colors"
                            >
                                <X size={15} strokeWidth={2}/>
                            </button>
                        </div>
                    ) : (
                        /* ── Idle drop zone ─────────────────────────────── */
                        <div
                            onDragOver={handleDragOver}
                            onDragLeave={handleDragLeave}
                            onDrop={handleDrop}
                            className={[
                                'flex flex-col items-center justify-center gap-3 rounded-card border-2 border-dashed p-10 text-center',
                                'transition-colors duration-150',
                                isDragging
                                    ? 'border-primary bg-primary-subtle'
                                    : formatError
                                        ? 'border-danger bg-danger-subtle'
                                        : 'border-border bg-card',
                            ].join(' ')}
                        >
                            <div
                                className={[
                                    'flex h-14 w-14 items-center justify-center rounded-badge',
                                    formatError ? 'bg-danger-subtle text-danger' : 'bg-surface text-text-muted',
                                ].join(' ')}
                            >
                                {formatError ? (
                                    <AlertCircle size={28} strokeWidth={1.5}/>
                                ) : (
                                    <UploadCloud size={28} strokeWidth={1.5}/>
                                )}
                            </div>

                            <div>
                                <p className="text-body-sm font-semibold text-text-primary">
                                    {formatError ? t('upload.wrongFormat') : t('upload.dropzoneTitle')}
                                </p>
                                {!formatError && (
                                    <p className="mt-0.5 text-body-sm text-text-secondary">
                                        {t('upload.dropzoneSubtitle')}
                                    </p>
                                )}
                                <p className="mt-1 text-caption text-text-muted">
                                    {t('upload.acceptedFormat')}
                                </p>
                            </div>

                            <button
                                type="button"
                                onClick={handleBrowseClick}
                                className="flex items-center gap-1.5 rounded-control border border-border bg-surface px-4 py-1.5 text-body-sm font-medium text-text-primary hover:bg-primary hover:border-primary hover:text-white transition-colors duration-150"
                            >
                                <FolderOpen size={14} strokeWidth={2}/>
                                Browse files
                            </button>
                        </div>
                    )}
                </>
            )}

            {/* ── Validation errors ────────────────────────────────────────────── */}
            {status === 'error' && validationErrors.length > 0 && (
                <div className="rounded-card border border-danger-subtle bg-danger-subtle p-4">
                    <div className="flex items-center gap-2 mb-3">
                        <AlertCircle size={16} className="text-danger" strokeWidth={2}/>
                        <p className="text-body-sm font-semibold text-danger">
                            {t('upload.validationErrors')}
                        </p>
                    </div>
                    <ul className="space-y-1 max-h-40 overflow-y-auto">
                        {validationErrors.map((err, i) => (
                            <li key={i} className="text-body-sm text-text-secondary">
                                <span className="font-medium">Row {err.row}</span> · {err.field}: {err.message}
                            </li>
                        ))}
                    </ul>
                </div>
            )}

            {/* ── Generic server error ─────────────────────────────────────────── */}
            {status === 'error' && serverError && validationErrors.length === 0 && (
                <div className="flex items-start gap-3 rounded-card border border-danger-subtle bg-danger-subtle p-4">
                    <AlertCircle size={16} className="mt-0.5 shrink-0 text-danger" strokeWidth={2}/>
                    <p className="text-body-sm text-danger">{serverError}</p>
                </div>
            )}

            {/* ── Template hint ────────────────────────────────────────────────── */}
            <div
                className="flex items-center justify-between gap-3 rounded-card border border-border bg-surface px-4 py-3">
                <p className="text-caption text-text-muted">
                    {t('upload.templateHint')}
                </p>

                <button
                    type="button"
                    onClick={handleDownloadSampleXlsx}
                    className="inline-flex shrink-0 items-center gap-1.5 rounded-control border border-border bg-card px-3 py-1.5 text-caption font-medium text-text-primary transition-colors hover:border-primary hover:bg-primary hover:text-white"
                >
                    <Download size={14} strokeWidth={2}/>
                    {t('upload.downloadXlsxTemplate')}
                </button>
            </div>

            {/* ── Actions ─────────────────────────────────────────────────────── */}
            <div className="flex w-full items-center gap-3">
                {status === 'success' ? (
                    <Button type="button" variant="secondary" fullWidth onClick={handleReset}>
                        {t('upload.changeFile')}
                    </Button>
                ) : (
                    <>
                        <Button
                            id="upload-submit-btn"
                            type="button"
                            variant="primary"
                            fullWidth
                            loading={status === 'loading'}
                            disabled={!selectedFile || status === 'loading'}
                            onClick={handleUpload}
                        >
                            {status === 'loading' ? t('upload.importing') : t('upload.importFile')}
                        </Button>
                        {selectedFile && status !== 'loading' && (
                            <Button type="button" variant="secondary" fullWidth onClick={handleRemoveFile}>
                                {t('upload.changeFile')}
                            </Button>
                        )}
                    </>
                )}
            </div>
        </div>
    );
}
