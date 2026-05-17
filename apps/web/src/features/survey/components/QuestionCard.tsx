import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  ChevronUp,
  ChevronDown,
  Archive,
  RotateCcw,
  Trash2,
  Plus,
  Star,
  ListChecks,
  AlignLeft,
} from 'lucide-react';
import type { SurveyQuestion, SurveyOption } from '../types/survey';

interface QuestionCardProps {
  question: SurveyQuestion;
  index: number;
  total: number;
  onMoveUp: () => void;
  onMoveDown: () => void;
  onArchive: () => void;
  onRestore: () => void;
  onDelete: () => void;
  onAddOption: (text: string) => void;
  onDeleteOption: (optionId: number) => void;
}

const TYPE_ICON: Record<string, React.ReactNode> = {
  RATING: <Star size={11} />,
  MULTIPLE_CHOICE: <ListChecks size={11} />,
  TEXT: <AlignLeft size={11} />,
};

export function QuestionCard({
  question,
  index,
  total,
  onMoveUp,
  onMoveDown,
  onArchive,
  onRestore,
  onDelete,
  onAddOption,
  onDeleteOption,
}: QuestionCardProps) {
  const { t } = useTranslation('survey');
  // Per-question local state — no cross-card state leak
  const [optionText, setOptionText] = useState('');

  const handleAddOption = () => {
    const trimmed = optionText.trim();
    if (!trimmed) return;
    onAddOption(trimmed);
    setOptionText('');
  };

  return (
    <div
      className={[
        'rounded-card border border-border p-4 transition-colors',
        question.archived ? 'bg-surface-subtle' : 'bg-card',
      ].join(' ')}
    >
      <div className="flex items-start gap-3">
        {/* Reorder controls */}
        <div className="flex flex-col gap-0.5 shrink-0 mt-0.5">
          <button
            type="button"
            onClick={onMoveUp}
            disabled={index === 0 || question.archived}
            aria-label={t('admin.questions.moveUp')}
            className="p-1 rounded text-text-muted hover:text-primary hover:bg-primary-subtle disabled:opacity-30 transition-colors"
          >
            <ChevronUp size={14} />
          </button>
          <button
            type="button"
            onClick={onMoveDown}
            disabled={index === total - 1 || question.archived}
            aria-label={t('admin.questions.moveDown')}
            className="p-1 rounded text-text-muted hover:text-primary hover:bg-primary-subtle disabled:opacity-30 transition-colors"
          >
            <ChevronDown size={14} />
          </button>
        </div>

        <div className="flex-1 min-w-0">
          {/* Type badge row */}
          <div className="flex items-center gap-2 mb-2">
            <span className="inline-flex items-center gap-1 text-xs font-medium px-2 py-0.5 rounded-full bg-surface-subtle text-text-muted border border-border">
              {TYPE_ICON[question.questionType]}
              {t(`admin.questions.type.${question.questionType}`)}
            </span>
            <span
              className={[
                'text-xs font-medium px-2 py-0.5 rounded-full border',
                question.archived
                  ? 'bg-surface-subtle text-text-muted border-border'
                  : 'bg-success-subtle text-success-fg border-success/20',
              ].join(' ')}
            >
              {question.archived ? t('admin.questions.archived') : t('admin.status.published')}
            </span>
          </div>

          <p className="text-sm font-medium text-text-primary">{question.questionText}</p>

          {/* Multiple choice options */}
          {question.questionType === 'MULTIPLE_CHOICE' && (
            <div className="mt-3 space-y-1.5">
              {question.options.map((opt: SurveyOption) => (
                <div
                  key={opt.id}
                  className="flex items-center justify-between gap-2 px-3 py-1.5 bg-surface-subtle rounded-control"
                >
                  <span className="text-sm text-text-secondary">• {opt.optionText}</span>
                  {!question.archived && (
                    <button
                      type="button"
                      onClick={() => onDeleteOption(opt.id)}
                      aria-label={t('admin.options.delete')}
                      className="text-text-muted hover:text-danger transition-colors"
                    >
                      <Trash2 size={13} />
                    </button>
                  )}
                </div>
              ))}

              {!question.archived && (
                <div className="flex gap-2 mt-2">
                  <input
                    type="text"
                    value={optionText}
                    onChange={e => setOptionText(e.target.value)}
                    onKeyDown={e => {
                      if (e.key === 'Enter') {
                        e.preventDefault();
                        handleAddOption();
                      }
                    }}
                    placeholder={t('admin.questions.form.optionPlaceholder')}
                    className="flex-1 h-9 px-[14px] rounded-control border border-border bg-surface text-text-primary text-sm focus:outline-none focus:border-primary focus:shadow-focus transition-colors"
                  />
                  <button
                    type="button"
                    onClick={handleAddOption}
                    disabled={!optionText.trim()}
                    aria-label={t('admin.options.add')}
                    className="h-9 w-9 flex items-center justify-center rounded-control border border-border bg-surface text-text-primary hover:bg-card-hover transition-colors disabled:opacity-40"
                  >
                    <Plus size={14} />
                  </button>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="flex shrink-0 items-center gap-1">
          {question.archived ? (
            <button
              type="button"
              onClick={onRestore}
              aria-label={t('admin.questions.restore')}
              title={t('admin.questions.restore')}
              className="p-1.5 rounded text-text-muted hover:text-primary hover:bg-primary-subtle transition-colors"
            >
              <RotateCcw size={15} />
            </button>
          ) : (
            <button
              type="button"
              onClick={onArchive}
              aria-label={t('admin.questions.archive')}
              title={t('admin.questions.archive')}
              className="p-1.5 rounded text-text-muted hover:text-warning-fg hover:bg-warning-subtle transition-colors"
            >
              <Archive size={15} />
            </button>
          )}
          <button
            type="button"
            onClick={onDelete}
            aria-label={t('admin.questions.delete')}
            title={t('admin.questions.delete')}
            className="p-1.5 rounded text-text-muted hover:text-danger hover:bg-danger-subtle transition-colors"
          >
            <Trash2 size={15} />
          </button>
        </div>
      </div>
    </div>
  );
}
