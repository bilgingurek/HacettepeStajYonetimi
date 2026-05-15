import { useTranslation } from 'react-i18next';
import { Star } from 'lucide-react';
import type { SurveyDetail, SurveyQuestion } from '../types/survey';

export function SurveyPreviewPanel({ survey }: { survey: SurveyDetail }) {
  const { t } = useTranslation('survey');
  const activeQuestions = survey.questions.filter(q => !q.archived);

  return (
    <div className="space-y-2">
      <p className="text-xs font-semibold uppercase tracking-wide text-text-muted px-0.5">
        {t('admin.builder.preview')}
      </p>

      <div className="bg-card rounded-card border border-border overflow-hidden">
        {/* Preview header — mimics student page */}
        <div className="bg-primary/5 border-b border-border px-4 py-3">
          <p className="text-sm font-semibold text-text-primary truncate">
            {survey.title || '—'}
          </p>
          <p className="text-xs text-text-muted mt-0.5">{t('student.form.subtitle')}</p>
        </div>

        {/* Questions */}
        <div className="p-4 space-y-4 max-h-[480px] overflow-y-auto">
          {activeQuestions.length === 0 ? (
            <p className="text-xs text-text-muted text-center py-6">
              {t('admin.questions.noQuestions')}
            </p>
          ) : (
            activeQuestions.map((q: SurveyQuestion, idx: number) => (
              <div key={q.id}>
                <p className="text-xs font-medium text-text-primary mb-1.5">
                  <span className="text-text-muted mr-1">{idx + 1}.</span>
                  {q.questionText}
                </p>

                {q.questionType === 'RATING' && (
                  <div className="flex gap-1">
                    {[1, 2, 3, 4, 5].map(s => (
                      <Star key={s} size={16} className="text-text-muted" strokeWidth={1.5} />
                    ))}
                  </div>
                )}

                {q.questionType === 'MULTIPLE_CHOICE' && (
                  <div className="space-y-1">
                    {q.options.map(opt => (
                      <div key={opt.id} className="flex items-center gap-2">
                        <div className="w-3 h-3 rounded-full border border-border shrink-0" />
                        <span className="text-xs text-text-secondary">{opt.optionText}</span>
                      </div>
                    ))}
                  </div>
                )}

                {q.questionType === 'TEXT' && (
                  <div className="h-10 rounded-control border border-border bg-surface-subtle" />
                )}
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}
