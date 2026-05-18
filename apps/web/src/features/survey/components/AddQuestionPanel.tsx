import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import { Button } from '../../../components/Button';
import { InputField } from '../../../components/InputField';
import { SelectField } from '../../../components/SelectField';
import type { CreateQuestionRequest, QuestionType } from '../types/survey';

const QUESTION_TYPES: QuestionType[] = ['RATING', 'MULTIPLE_CHOICE', 'TEXT'];

interface AddQuestionPanelProps {
  onAdd: (req: CreateQuestionRequest) => void;
  onCancel: () => void;
  isAdding: boolean;
}

export function AddQuestionPanel({ onAdd, onCancel, isAdding }: AddQuestionPanelProps) {
  const { t } = useTranslation('survey');
  const [questionText, setQuestionText] = useState('');
  const [questionType, setQuestionType] = useState<QuestionType>('RATING');
  const [options, setOptions] = useState<string[]>([]);
  const [optionText, setOptionText] = useState('');

  const addOption = () => {
    const trimmed = optionText.trim();
    if (!trimmed) return;
    setOptions(prev => [...prev, trimmed]);
    setOptionText('');
  };

  const removeOption = (i: number) =>
    setOptions(prev => prev.filter((_, idx) => idx !== i));

  const handleTypeChange = (type: QuestionType) => {
    setQuestionType(type);
    setOptions([]);
    setOptionText('');
  };

  const canSubmit =
    questionText.trim().length > 0 &&
    (questionType !== 'MULTIPLE_CHOICE' || options.length >= 2);

  const handleSubmit = () => {
    if (!canSubmit) return;
    onAdd({
      questionText: questionText.trim(),
      questionType,
      options: questionType === 'MULTIPLE_CHOICE' ? options : undefined,
    });
  };

  return (
    <div className="rounded-card border border-border-strong bg-primary-subtle/10 p-4 space-y-4">
      <SelectField
        label={t('admin.questions.form.questionType')}
        value={questionType}
        onChange={e => handleTypeChange(e.target.value as QuestionType)}
        className="bg-card"
        autoFocus
      >
        {QUESTION_TYPES.map(type => (
          <option key={type} value={type}>
            {t(`admin.questions.type.${type}`)}
          </option>
        ))}
      </SelectField>

      <InputField
        label={t('admin.questions.form.questionText')}
        type="text"
        value={questionText}
        onChange={e => setQuestionText(e.target.value)}
        className="bg-card"
      />

      {questionType === 'MULTIPLE_CHOICE' && (
        <div className="flex flex-col gap-form-label-gap">
          <label className="text-label text-text-primary font-sans">
            {t('admin.questions.form.options')}
            {options.length < 2 && (
              <span className="ml-2 text-xs text-danger font-normal">
                ({t('admin.questions.minOptions')})
              </span>
            )}
          </label>

          <div className="space-y-2">
            {options.map((opt, i) => (
              <div
                key={i}
                className="flex items-center justify-between gap-2 px-3 py-2 bg-card rounded-control border border-border"
              >
                <span className="text-sm text-text-secondary">• {opt}</span>
                <button
                  type="button"
                  onClick={() => removeOption(i)}
                  className="text-text-muted hover:text-danger transition-colors"
                  aria-label={t('admin.options.delete')}
                >
                  <Trash2 size={13} />
                </button>
              </div>
            ))}

            <div className="flex gap-2">
              <input
                type="text"
                value={optionText}
                onChange={e => setOptionText(e.target.value)}
                onKeyDown={e => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    addOption();
                  }
                }}
                placeholder={t('admin.questions.form.optionPlaceholder')}
                className="flex-1 h-11 px-[14px] rounded-control border border-border bg-card text-text-primary text-sm focus:outline-none focus:border-primary focus:shadow-focus transition-colors"
              />
              <button
                type="button"
                onClick={addOption}
                disabled={!optionText.trim()}
                className="h-11 px-4 rounded-control border border-border bg-card text-text-primary text-sm font-medium hover:bg-card-hover transition-colors disabled:opacity-40"
              >
                {t('admin.questions.form.addOption')}
              </button>
            </div>
          </div>
        </div>
      )}

      <div className="flex justify-end gap-2 pt-3 border-t border-border">
        <Button variant="secondary" type="button" onClick={onCancel}>
          {t('admin.builder.cancelAdd')}
        </Button>
        <Button type="button" onClick={handleSubmit} disabled={!canSubmit} loading={isAdding}>
          {t('admin.questions.form.submit')}
        </Button>
      </div>
    </div>
  );
}
