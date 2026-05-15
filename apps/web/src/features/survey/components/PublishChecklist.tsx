import { useTranslation } from 'react-i18next';
import { Check, X } from 'lucide-react';
import type { SurveyDetail } from '../types/survey';

export interface ChecklistResult {
  hasTitle: boolean;
  hasPeriod: boolean;
  hasQuestions: boolean;
  choicesHaveOptions: boolean;
}

export function getChecklistResult(survey: SurveyDetail): ChecklistResult {
  const active = survey.questions.filter(q => !q.archived);
  const mcQuestions = active.filter(q => q.questionType === 'MULTIPLE_CHOICE');
  return {
    hasTitle: survey.title.trim().length > 0,
    hasPeriod: survey.academicPeriodId > 0,
    hasQuestions: active.length > 0,
    choicesHaveOptions: mcQuestions.every(q => q.options.length >= 2),
  };
}

export function isReadyToPublish(survey: SurveyDetail): boolean {
  const c = getChecklistResult(survey);
  return c.hasTitle && c.hasPeriod && c.hasQuestions && c.choicesHaveOptions;
}

export function PublishChecklist({ survey }: { survey: SurveyDetail }) {
  const { t } = useTranslation('survey');
  const result = getChecklistResult(survey);
  const ready = isReadyToPublish(survey);

  const items: Array<{ key: keyof ChecklistResult; label: string }> = [
    { key: 'hasTitle', label: t('admin.checklist.hasTitle') },
    { key: 'hasPeriod', label: t('admin.checklist.hasPeriod') },
    { key: 'hasQuestions', label: t('admin.checklist.hasQuestions') },
    { key: 'choicesHaveOptions', label: t('admin.checklist.choicesHaveOptions') },
  ];

  return (
    <div className="space-y-2">
      <p className="text-xs font-semibold uppercase tracking-wide text-text-muted px-0.5">
        {t('admin.checklist.title')}
      </p>

      <div className="bg-card rounded-card border border-border p-4 space-y-2.5">
        {items.map(item => (
          <div key={item.key} className="flex items-center gap-2.5">
            <div
              className={[
                'w-4 h-4 rounded-full flex items-center justify-center shrink-0',
                result[item.key]
                  ? 'bg-success-subtle text-success-fg'
                  : 'bg-danger-subtle text-danger',
              ].join(' ')}
            >
              {result[item.key] ? <Check size={10} strokeWidth={3} /> : <X size={10} strokeWidth={3} />}
            </div>
            <span
              className={[
                'text-xs',
                result[item.key] ? 'text-text-secondary' : 'text-text-muted',
              ].join(' ')}
            >
              {item.label}
            </span>
          </div>
        ))}

        <div
          className={[
            'mt-2 pt-2.5 border-t border-border text-xs font-semibold',
            ready ? 'text-success-fg' : 'text-text-muted',
          ].join(' ')}
        >
          {ready ? t('admin.checklist.ready') : t('admin.checklist.notReady')}
        </div>
      </div>
    </div>
  );
}
