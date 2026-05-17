import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useLocation, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { BarChart2, ClipboardList, Plus, Trash2, AlertTriangle, X } from 'lucide-react';
import { Button } from '../../../components/Button';
import { InputField } from '../../../components/InputField';
import { ConfirmModal } from '../../../components/ConfirmModal';
import { SurveyListPanel } from '../components/SurveyListPanel';
import { SurveyBasicsForm } from '../components/SurveyBasicsForm';
import { QuestionCard } from '../components/QuestionCard';
import { AddQuestionPanel } from '../components/AddQuestionPanel';
import { isReadyToPublish } from '../components/PublishChecklist';
import {
  listSurveys,
  createSurvey,
  updateSurvey,
  deleteSurvey,
  getSurveyDetail,
  addQuestion,
  archiveQuestion,
  restoreQuestion,
  deleteQuestion,
  moveQuestionUp,
  moveQuestionDown,
  addOption,
  deleteOption,
} from '../services/surveyApi';
import type {
  SurveySummary,
  SurveyQuestion,
  CreateSurveyRequest,
  CreateQuestionRequest,
} from '../types/survey';

// ── Create Survey Modal ──────────────────────────────────────────────────────

function CreateSurveyModal({
  onClose,
  onCreated,
}: {
  onClose: () => void;
  onCreated: (id: number) => void;
}) {
  const { t } = useTranslation('survey');
  const [form, setForm] = useState<CreateSurveyRequest>({
    academicPeriodId: 0,
    title: '',
    responseEditDeadline: null,
  });

  const mutation = useMutation({
    mutationFn: createSurvey,
    onSuccess: created => onCreated(created.id),
  });

  return (
    <>
      <div
        className="fixed inset-0 z-[100] bg-black/40 backdrop-blur-sm animate-in fade-in duration-200"
        onClick={onClose}
        aria-hidden="true"
      />
      <div
        role="dialog"
        aria-modal="true"
        className="fixed left-1/2 top-1/2 z-[101] -translate-x-1/2 -translate-y-1/2 w-full max-w-md rounded-card border border-border bg-surface shadow-xl animate-in zoom-in-95 fade-in duration-200"
      >
        <div className="flex items-center justify-between px-6 py-4 border-b border-border">
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-primary-subtle text-primary flex items-center justify-center shrink-0">
              <ClipboardList size={16} />
            </div>
            <h2 className="text-h4 text-text-primary">{t('admin.create.title')}</h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="text-text-muted hover:text-text-primary transition-colors"
          >
            <X size={18} />
          </button>
        </div>

        <div className="p-6 space-y-4">
          <InputField
            label={t('admin.create.periodLabel')}
            type="number"
            min={1}
            value={form.academicPeriodId || ''}
            onChange={e => setForm(p => ({ ...p, academicPeriodId: Number(e.target.value) }))}
          />
          <InputField
            label={t('admin.create.titleLabel')}
            type="text"
            value={form.title}
            onChange={e => setForm(p => ({ ...p, title: e.target.value }))}
            onKeyDown={e => {
              if (e.key === 'Enter' && form.title.trim() && form.academicPeriodId > 0) {
                mutation.mutate(form);
              }
            }}
          />
          <InputField
            label={t('admin.create.responseEditDeadlineLabel')}
            type="date"
            value={form.responseEditDeadline ?? ''}
            onChange={e =>
              setForm(p => ({ ...p, responseEditDeadline: e.target.value || null }))
            }
          />

          {mutation.isError && (
            <p className="text-sm text-danger">{(mutation.error as Error).message}</p>
          )}

          <div className="flex justify-end gap-3 pt-2 border-t border-border">
            <Button variant="secondary" type="button" onClick={onClose}>
              {t('admin.delete.cancel')}
            </Button>
            <Button
              type="button"
              onClick={() => mutation.mutate(form)}
              disabled={!form.title.trim() || form.academicPeriodId <= 0}
              loading={mutation.isPending}
            >
              {t('admin.create.submit')}
            </Button>
          </div>
        </div>
      </div>
    </>
  );
}

// ── Main Page ────────────────────────────────────────────────────────────────

export function SurveyManagementPage() {
  const { t } = useTranslation('survey');
  const qc = useQueryClient();
  const navigate = useNavigate();
  const location = useLocation();
  const surveyBasePath = location.pathname.startsWith('/coordinator')
    ? '/coordinator/surveys'
    : '/admin/surveys';
  const surveyIdParam = new URLSearchParams(location.search).get('surveyId');
  const parsedSurveyId = Number(surveyIdParam);
  const selectedSurveyId = Number.isFinite(parsedSurveyId) && parsedSurveyId > 0
    ? parsedSurveyId
    : null;
  const navigateToSurvey = (id: number | null) => {
    navigate(id ? `${surveyBasePath}?surveyId=${id}` : surveyBasePath, { replace: true });
  };

  const [showCreate, setShowCreate] = useState(false);
  const [showAddQuestion, setShowAddQuestion] = useState(false);
  const [deleteConfirmId, setDeleteConfirmId] = useState<number | null>(null);
  const [archiveConfirmId, setArchiveConfirmId] = useState<number | null>(null);
  const [questionDeleteConfirmId, setQuestionDeleteConfirmId] = useState<number | null>(null);

  const { data: surveys = [], isLoading } = useQuery<SurveySummary[]>({
    queryKey: ['admin-surveys'],
    queryFn: listSurveys,
  });

  const { data: selectedSurvey } = useQuery({
    queryKey: ['admin-survey-detail', selectedSurveyId],
    queryFn: () => getSurveyDetail(selectedSurveyId!),
    enabled: !!selectedSurveyId,
  });

  const invalidateSurveys = () => qc.invalidateQueries({ queryKey: ['admin-surveys'] });
  const invalidateDetail = () => {
    if (selectedSurveyId) {
      qc.invalidateQueries({ queryKey: ['admin-survey-detail', selectedSurveyId] });
      qc.invalidateQueries({ queryKey: ['survey-statistics', selectedSurveyId] });
      qc.invalidateQueries({ queryKey: ['student-survey'] });
    }
  };
  const invalidateAll = () => {
    invalidateSurveys();
    invalidateDetail();
    qc.invalidateQueries({ queryKey: ['survey-status'] });
    qc.invalidateQueries({ queryKey: ['student-survey'] });
  };

  const deleteMutation = useMutation({
    mutationFn: deleteSurvey,
    onSuccess: () => {
      invalidateSurveys();
      navigateToSurvey(null);
      setDeleteConfirmId(null);
    },
  });

  const toggleActiveMutation = useMutation({
    mutationFn: ({
      id,
      active,
      title,
      description,
      responseEditDeadline,
    }: {
      id: number;
      active: boolean;
      title: string;
      description?: string;
      responseEditDeadline?: string | null;
    }) =>
      updateSurvey(id, {
        title,
        description,
        active,
        responseEditDeadline: responseEditDeadline ?? null,
      }),
    onSuccess: invalidateAll,
  });

  const addQuestionMutation = useMutation({
    mutationFn: (req: CreateQuestionRequest) => addQuestion(selectedSurveyId!, req),
    onSuccess: () => {
      invalidateDetail();
      setShowAddQuestion(false);
    },
  });

  const archiveMutation = useMutation({
    mutationFn: (qId: number) => archiveQuestion(selectedSurveyId!, qId),
    onSuccess: () => {
      invalidateDetail();
      setArchiveConfirmId(null);
    },
  });

  const restoreMutation = useMutation({
    mutationFn: (qId: number) => restoreQuestion(selectedSurveyId!, qId),
    onSuccess: invalidateDetail,
  });

  const deleteQuestionMutation = useMutation({
    mutationFn: (qId: number) => deleteQuestion(selectedSurveyId!, qId),
    onSuccess: () => {
      invalidateDetail();
      setQuestionDeleteConfirmId(null);
    },
  });

  const moveUpMutation = useMutation({
    mutationFn: (qId: number) => moveQuestionUp(selectedSurveyId!, qId),
    onSuccess: invalidateDetail,
  });

  const moveDownMutation = useMutation({
    mutationFn: (qId: number) => moveQuestionDown(selectedSurveyId!, qId),
    onSuccess: invalidateDetail,
  });

  const addOptionMutation = useMutation({
    mutationFn: ({ qId, text }: { qId: number; text: string }) =>
      addOption(selectedSurveyId!, qId, text),
    onSuccess: invalidateDetail,
  });

  const deleteOptionMutation = useMutation({
    mutationFn: ({ qId, oId }: { qId: number; oId: number }) =>
      deleteOption(selectedSurveyId!, qId, oId),
    onSuccess: invalidateDetail,
  });

  const currentSummary = surveys.find(s => s.id === selectedSurveyId);
  const submissionCount = currentSummary?.submissionCount ?? 0;
  const canDelete = submissionCount === 0;
  const canPublish = selectedSurvey ? isReadyToPublish(selectedSurvey) : false;

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-48">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    );
  }

  return (
    <div className="flex min-h-[calc(100vh-8rem)] flex-col overflow-hidden rounded-card border border-border bg-surface shadow-card">
      {/* ── Three-column layout ───────────────────────────────────────── */}
      <div className="grid grid-cols-1 lg:grid-cols-[16rem_minmax(0,1fr)] flex-1">
        {/* Left: survey list */}
        <div className="lg:border-r border-border bg-surface lg:overflow-y-auto">
          <SurveyListPanel
            surveys={surveys}
            selectedId={selectedSurveyId}
            onSelect={id => {
              navigateToSurvey(id);
              setShowAddQuestion(false);
            }}
            onNew={() => setShowCreate(true)}
          />
        </div>

        {/* Center: builder */}
        <div className="min-h-[400px]">
          {!selectedSurvey ? (
            <div className="flex flex-col items-center justify-center h-full min-h-[400px] text-center px-8 py-16">
              <ClipboardList size={48} className="text-text-muted mb-4 opacity-25" />
              <p className="text-h4 text-text-muted">{t('admin.emptyState.title')}</p>
              <p className="text-body-sm text-text-muted mt-1 mb-6 max-w-xs">
                {t('admin.emptyState.description')}
              </p>
              <Button onClick={() => setShowCreate(true)}>
                <Plus size={16} />
                {t('admin.emptyState.cta')}
              </Button>
            </div>
          ) : (
            <div className="p-6 space-y-6">
              <div className="flex flex-wrap items-center justify-end gap-2">
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() =>
                    navigate(`${surveyBasePath}/${selectedSurvey.id}/statistics`, {
                      state: { surveyTitle: selectedSurvey.title },
                    })
                  }
                >
                  <BarChart2 size={14} />
                  {t('admin.viewStatistics')}
                </Button>

                <span
                  className={[
                    'text-xs font-medium px-2.5 py-1 rounded-full',
                    selectedSurvey.active
                      ? 'bg-success-subtle text-success-fg'
                      : 'bg-surface-subtle text-text-muted border border-border',
                  ].join(' ')}
                >
                  {selectedSurvey.active ? t('admin.status.published') : t('admin.status.draft')}
                </span>

                <Button
                  variant={selectedSurvey.active ? 'secondary' : 'primary'}
                  disabled={!selectedSurvey.active && !canPublish}
                  loading={toggleActiveMutation.isPending}
                  onClick={() =>
                    toggleActiveMutation.mutate({
                      id: selectedSurvey.id,
                      active: !selectedSurvey.active,
                      title: selectedSurvey.title,
                      description: selectedSurvey.description ?? undefined,
                      responseEditDeadline: selectedSurvey.responseEditDeadline,
                    })
                  }
                >
                  {selectedSurvey.active ? t('admin.status.unpublish') : t('admin.status.publish')}
                </Button>

                {canDelete ? (
                  <button
                    type="button"
                    onClick={() => setDeleteConfirmId(selectedSurvey.id)}
                    aria-label={t('admin.delete.confirmTitle')}
                    className="h-11 px-3 rounded-control border border-danger/30 bg-danger-subtle text-danger hover:bg-danger hover:text-white transition-colors"
                  >
                    <Trash2 size={16} />
                  </button>
                ) : (
                  <div className="relative group">
                    <button
                      type="button"
                      disabled
                      aria-label={t('admin.delete.hasSubmissions')}
                      className="h-11 px-3 rounded-control border border-border bg-surface-subtle text-text-muted cursor-not-allowed opacity-60"
                    >
                      <Trash2 size={16} />
                    </button>
                    <div className="absolute right-0 top-full mt-2 z-20 w-64 p-3 bg-card border border-border rounded-card shadow-xl pointer-events-none opacity-0 group-hover:opacity-100 transition-opacity">
                      <div className="flex items-start gap-2">
                        <AlertTriangle size={14} className="text-warning-fg mt-0.5 shrink-0" />
                        <p className="text-xs text-text-secondary">{t('admin.delete.hasSubmissions')}</p>
                      </div>
                    </div>
                  </div>
                )}
              </div>

              {/* Basics section */}
              <section>
                <div className="mb-4">
                  <h2 className="text-h4 text-text-primary">{t('admin.builder.basics')}</h2>
                </div>
                <div className="bg-card rounded-card border border-border shadow-card p-card-padding">
                  {/* key resets the form when a different survey is selected */}
                  <SurveyBasicsForm
                    key={selectedSurvey.id}
                    survey={selectedSurvey}
                    onUpdated={invalidateAll}
                  />
                </div>
              </section>

              {/* Questions section */}
              <section>
                <div className="flex items-start justify-between gap-4 mb-4">
                  <div>
                    <h2 className="text-h4 text-text-primary">
                      {t('admin.builder.questionsSection')}
                    </h2>
                  </div>
                  {!showAddQuestion && (
                    <Button type="button" onClick={() => setShowAddQuestion(true)}>
                      <Plus size={14} />
                      {t('admin.builder.addQuestion')}
                    </Button>
                  )}
                </div>

                <div className="space-y-3">
                  {selectedSurvey.questions.map((q: SurveyQuestion, idx: number) => (
                    <QuestionCard
                      key={q.id}
                      question={q}
                      index={idx}
                      total={selectedSurvey.questions.length}
                      onMoveUp={() => moveUpMutation.mutate(q.id)}
                      onMoveDown={() => moveDownMutation.mutate(q.id)}
                      onArchive={() => setArchiveConfirmId(q.id)}
                      onRestore={() => restoreMutation.mutate(q.id)}
                      onDelete={() => setQuestionDeleteConfirmId(q.id)}
                      onAddOption={text => addOptionMutation.mutate({ qId: q.id, text })}
                      onDeleteOption={oId => deleteOptionMutation.mutate({ qId: q.id, oId })}
                    />
                  ))}

                  {selectedSurvey.questions.length === 0 && !showAddQuestion && (
                    <div className="rounded-card border border-dashed border-border p-10 text-center">
                      <p className="text-sm text-text-muted">{t('admin.questions.noQuestions')}</p>
                    </div>
                  )}

                  {showAddQuestion && (
                    <AddQuestionPanel
                      onAdd={req => addQuestionMutation.mutate(req)}
                      onCancel={() => setShowAddQuestion(false)}
                      isAdding={addQuestionMutation.isPending}
                    />
                  )}
                </div>
              </section>
            </div>
          )}
        </div>

      </div>

      {/* ── Modals ───────────────────────────────────────────────────── */}
      {showCreate && (
        <CreateSurveyModal
          onClose={() => setShowCreate(false)}
          onCreated={id => {
            invalidateSurveys();
            navigateToSurvey(id);
            setShowCreate(false);
            setShowAddQuestion(false);
          }}
        />
      )}

      <ConfirmModal
        isOpen={!!deleteConfirmId}
        onClose={() => setDeleteConfirmId(null)}
        onConfirm={() => deleteConfirmId !== null && deleteMutation.mutate(deleteConfirmId)}
        title={t('admin.delete.confirmTitle')}
        description={t('admin.delete.confirmMessage')}
        confirmText={t('admin.delete.confirm')}
        cancelText={t('admin.delete.cancel')}
        variant="danger"
        isLoading={deleteMutation.isPending}
      />

      <ConfirmModal
        isOpen={!!archiveConfirmId}
        onClose={() => setArchiveConfirmId(null)}
        onConfirm={() => archiveConfirmId !== null && archiveMutation.mutate(archiveConfirmId)}
        title={t('admin.questions.archiveTitle')}
        description={t('admin.questions.archiveConfirm')}
        confirmText={t('admin.questions.archive')}
        cancelText={t('admin.delete.cancel')}
        variant="primary"
        isLoading={archiveMutation.isPending}
      />

      <ConfirmModal
        isOpen={!!questionDeleteConfirmId}
        onClose={() => setQuestionDeleteConfirmId(null)}
        onConfirm={() =>
          questionDeleteConfirmId !== null && deleteQuestionMutation.mutate(questionDeleteConfirmId)
        }
        title={t('admin.questions.deleteTitle')}
        description={t('admin.questions.deleteConfirm')}
        confirmText={t('admin.questions.delete')}
        cancelText={t('admin.delete.cancel')}
        variant="danger"
        isLoading={deleteQuestionMutation.isPending}
      />
    </div>
  );
}
