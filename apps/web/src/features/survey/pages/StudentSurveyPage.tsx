import { useEffect, useState } from 'react';
import { useParams, useSearchParams, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useQuery, useMutation } from '@tanstack/react-query';
import {
  AlertCircle,
  CheckCircle,
  ClipboardList,
  Clock3,
  Eye,
  ShieldCheck,
  Star,
} from 'lucide-react';
import { Button } from '../../../components/Button';
import { getStudentSurvey, submitSurvey } from '../services/surveyApi';
import type { AnswerItem, SurveyQuestion, SurveyOption } from '../types/survey';

function RatingInput({
  value,
  onChange,
  hasError,
  disabled,
}: {
  value: number | undefined;
  onChange: (v: number) => void;
  hasError: boolean;
  disabled: boolean;
}) {
  const { t } = useTranslation('survey');
  const [hovered, setHovered] = useState<number | undefined>(undefined);
  const active = disabled ? value : hovered ?? value;

  return (
    <div className="mt-3 flex gap-1">
      {[1, 2, 3, 4, 5].map(star => (
        <button
          key={star}
          type="button"
          disabled={disabled}
          onClick={() => onChange(star)}
          onMouseEnter={() => !disabled && setHovered(star)}
          onMouseLeave={() => setHovered(undefined)}
          aria-label={t('student.form.rating.stars', { count: star })}
          className={[
            'rounded p-0.5 transition-all duration-100',
            disabled ? 'cursor-default' : '',
            hasError ? 'focus:ring-danger' : '',
          ].join(' ')}
        >
          <Star
            size={32}
            strokeWidth={1.5}
            className={
              active !== undefined && star <= active
                ? 'text-warning-fg'
                : 'text-text-muted'
            }
            fill={active !== undefined && star <= active ? 'currentColor' : 'none'}
          />
        </button>
      ))}
      {value !== undefined && (
        <span className="ml-2 self-center text-sm text-text-muted">
          {value} / 5
        </span>
      )}
    </div>
  );
}

function RadioOption({
  name,
  checked,
  onChange,
  label,
  disabled,
}: {
  name: string;
  checked: boolean;
  onChange: () => void;
  label: string;
  disabled: boolean;
}) {
  return (
    <label
      className={[
        'flex items-center gap-3 rounded-control border px-4 py-3 transition-colors',
        disabled ? 'cursor-default' : 'cursor-pointer',
        checked
          ? 'border-primary bg-primary-subtle/40 text-primary'
          : 'border-border bg-surface text-text-secondary',
        !disabled && !checked ? 'hover:border-primary/50 hover:bg-surface-muted' : '',
      ].join(' ')}
    >
      <input
        type="radio"
        name={name}
        checked={checked}
        disabled={disabled}
        onChange={onChange}
        className="sr-only"
      />
      <div
        className={[
          'flex h-4 w-4 shrink-0 items-center justify-center rounded-full border-2 transition-colors',
          checked ? 'border-primary' : 'border-border',
        ].join(' ')}
      >
        {checked && <div className="h-2 w-2 rounded-full bg-primary" />}
      </div>
      <span className="text-sm font-medium">{label}</span>
    </label>
  );
}

function hasAnswer(question: SurveyQuestion, answer?: AnswerItem) {
  return (
    (question.questionType === 'RATING' && !!answer?.ratingValue) ||
    (question.questionType === 'MULTIPLE_CHOICE' && !!answer?.optionId) ||
    (question.questionType === 'TEXT' && !!answer?.textValue?.trim())
  );
}

export function StudentSurveyPage() {
  const { surveyId } = useParams<{ surveyId: string }>();
  const [searchParams] = useSearchParams();
  const internshipId = searchParams.get('internshipId');
  const navigate = useNavigate();
  const { t } = useTranslation('survey');

  const [answers, setAnswers] = useState<Record<number, AnswerItem>>({});
  const [errors, setErrors] = useState<Record<number, boolean>>({});
  const [submitted, setSubmitted] = useState(false);

  const { data: survey, isLoading, isError } = useQuery({
    queryKey: ['student-survey', surveyId, internshipId],
    queryFn: () => getStudentSurvey(Number(surveyId), Number(internshipId)),
    enabled: !!surveyId && !!internshipId,
  });

  useEffect(() => {
    if (!survey) return;

    const initial: Record<number, AnswerItem> = {};
    for (const answer of survey.answers ?? []) {
      initial[answer.questionId] = {
        questionId: answer.questionId,
        ratingValue: answer.ratingValue,
        optionId: answer.optionId,
        textValue: answer.textValue,
      };
    }

    setAnswers(initial);
    setErrors({});
  }, [survey?.id, survey?.submissionUpdatedAt]);

  const mutation = useMutation({
    mutationFn: () =>
      submitSurvey(Number(surveyId), Number(internshipId), {
        answers: Object.values(answers),
      }),
    onSuccess: () => setSubmitted(true),
  });

  const setAnswer = (questionId: number, partial: Partial<AnswerItem>) => {
    if (!survey?.editable) return;

    setAnswers(prev => ({
      ...prev,
      [questionId]: { ...prev[questionId], questionId, ...partial },
    }));
    setErrors(prev => ({ ...prev, [questionId]: false }));
  };

  const handleSubmit = () => {
    if (!survey?.editable) return;

    const newErrors: Record<number, boolean> = {};
    let valid = true;
    for (const q of survey.questions) {
      if (!hasAnswer(q, answers[q.id])) {
        newErrors[q.id] = true;
        valid = false;
      }
    }
    setErrors(newErrors);
    if (valid) mutation.mutate();
  };

  const answeredCount = survey
    ? survey.questions.filter(q => hasAnswer(q, answers[q.id])).length
    : 0;
  const totalCount = survey?.questions.length ?? 0;
  const readOnly = !!survey && !survey.editable;
  const wasUpdate = !!survey?.alreadySubmitted;
  const errorKey = mutation.error instanceof Error ? mutation.error.message : '';
  const errorMessage = errorKey
    ? t(`student.form.errors.${errorKey}`, errorKey)
    : '';

  if (isLoading) {
    return (
      <div className="flex min-h-[300px] items-center justify-center">
        <div className="h-8 w-8 animate-spin rounded-full border-b-2 border-primary" />
      </div>
    );
  }

  if (isError || !survey || !internshipId) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-8">
        <div className="flex items-start gap-4 rounded-card border border-danger/30 bg-danger-subtle p-6">
          <AlertCircle size={20} className="mt-0.5 shrink-0 text-danger" />
          <p className="text-sm text-danger">{t('student.noSurvey')}</p>
        </div>
      </div>
    );
  }

  if (submitted) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-16">
        <div className="flex flex-col items-center gap-5 rounded-card border border-border bg-card p-card-padding text-center shadow-card">
          <div className="flex h-16 w-16 items-center justify-center rounded-full bg-success-subtle">
            <CheckCircle size={32} className="text-success-fg" />
          </div>
          <div>
            <h2 className="text-h3 text-text-primary">
              {wasUpdate ? t('student.form.updateSuccessTitle') : t('student.form.successTitle')}
            </h2>
            <p className="mt-2 text-body text-text-muted">
              {wasUpdate ? t('student.form.updateSuccessMessage') : t('student.form.successMessage')}
            </p>
          </div>
          <Button variant="secondary" onClick={() => navigate('/student/surveys')}>
            {t('common:back', 'Geri')}
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-8">
      <div className="mb-8">
        <div className="mb-4 flex items-start gap-3">
          <div className="mt-0.5 flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-primary-subtle text-primary">
            <ClipboardList size={20} />
          </div>
          <div>
            <h1 className="text-h2 leading-tight text-text-primary">{survey.title}</h1>
            {survey.description && (
              <p className="mt-1 text-body text-text-muted">{survey.description}</p>
            )}
          </div>
        </div>

        <div className="space-y-3">
          <div className="flex items-center gap-2 rounded-control border border-primary/20 bg-primary-subtle/50 px-4 py-2.5">
            <ShieldCheck size={15} className="shrink-0 text-primary" />
            <p className="text-sm font-medium text-primary">{t('student.form.subtitle')}</p>
          </div>

          {readOnly ? (
            <div className="flex items-start gap-3 rounded-control border border-border bg-surface-muted px-4 py-3">
              <Eye size={16} className="mt-0.5 shrink-0 text-text-muted" />
              <div>
                <p className="text-body-sm font-semibold text-text-primary">
                  {t('student.form.viewOnlyTitle')}
                </p>
                <p className="text-body-sm text-text-muted">
                  {t('student.form.viewOnlyText')}
                </p>
              </div>
            </div>
          ) : (
            <div className="flex items-center gap-2 rounded-control border border-border bg-surface px-4 py-2.5">
              <Clock3 size={15} className="shrink-0 text-text-muted" />
              <p className="text-sm text-text-muted">
                {survey.responseEditDeadline
                  ? t('student.form.deadlineText', { date: survey.responseEditDeadline })
                  : t('student.form.noDeadlineText')}
              </p>
            </div>
          )}
        </div>
      </div>

      <div className="mb-6 flex items-center justify-between text-xs text-text-muted">
        <span>
          {answeredCount} / {totalCount} {t('student.form.progressAnswered')}
        </span>
        <div className="mx-4 h-1.5 flex-1 overflow-hidden rounded-full bg-surface-muted">
          <div
            className="h-full rounded-full bg-primary transition-all duration-300"
            style={{ width: totalCount > 0 ? `${(answeredCount / totalCount) * 100}%` : '0%' }}
          />
        </div>
        <span>{totalCount > 0 ? Math.round((answeredCount / totalCount) * 100) : 0}%</span>
      </div>

      <div className="space-y-4">
        {survey.questions.map((q: SurveyQuestion, index: number) => (
          <div
            key={q.id}
            className={[
              'rounded-card border bg-card p-6 transition-colors',
              errors[q.id] ? 'border-danger' : 'border-border',
            ].join(' ')}
          >
            <div className="mb-1 flex items-start gap-3">
              <span className="mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-primary text-xs font-bold text-primary-fg">
                {index + 1}
              </span>
              <p className="text-body font-medium text-text-primary">{q.questionText}</p>
            </div>

            <div className="pl-9">
              {q.questionType === 'RATING' && (
                <RatingInput
                  value={answers[q.id]?.ratingValue}
                  onChange={v => setAnswer(q.id, { ratingValue: v })}
                  hasError={errors[q.id] ?? false}
                  disabled={readOnly}
                />
              )}

              {q.questionType === 'MULTIPLE_CHOICE' && (
                <div className="mt-3 space-y-2">
                  {q.options.map((opt: SurveyOption) => (
                    <RadioOption
                      key={opt.id}
                      name={`q-${q.id}`}
                      checked={answers[q.id]?.optionId === opt.id}
                      onChange={() => setAnswer(q.id, { optionId: opt.id })}
                      label={opt.optionText}
                      disabled={readOnly}
                    />
                  ))}
                </div>
              )}

              {q.questionType === 'TEXT' && (
                <textarea
                  rows={3}
                  disabled={readOnly}
                  placeholder={t('student.form.textPlaceholder')}
                  value={answers[q.id]?.textValue ?? ''}
                  onChange={e => setAnswer(q.id, { textValue: e.target.value })}
                  className={[
                    'mt-3 w-full resize-none rounded-control border bg-surface px-[14px] py-3 font-sans text-sm text-text-primary',
                    'transition-colors duration-150 focus:outline-none focus:shadow-focus',
                    readOnly ? 'cursor-default text-text-secondary' : '',
                    errors[q.id]
                      ? 'border-danger focus:border-danger'
                      : 'border-border focus:border-primary',
                  ].join(' ')}
                />
              )}

              {errors[q.id] && (
                <p className="mt-2 flex items-center gap-1.5 text-sm text-danger">
                  <AlertCircle size={13} />
                  {t('student.form.required')}
                </p>
              )}
            </div>
          </div>
        ))}
      </div>

      <div className="mt-8 flex flex-col items-center justify-between gap-4 border-t border-border pt-6 sm:flex-row">
        <p className="order-2 text-sm text-text-muted sm:order-1">
          {!readOnly && answeredCount < totalCount && (
            <span className="font-medium text-warning-fg">
              {totalCount - answeredCount}{' '}
            </span>
          )}
          {readOnly
            ? t('student.form.viewOnlyFooter')
            : answeredCount < totalCount
              ? t('student.form.required')
              : t('student.form.subtitle')}
        </p>

        {readOnly ? (
          <Button
            variant="secondary"
            onClick={() => navigate('/student/surveys')}
            className="order-1 w-full sm:order-2 sm:w-auto"
          >
            {t('common:back', 'Geri')}
          </Button>
        ) : (
          <Button
            onClick={handleSubmit}
            loading={mutation.isPending}
            disabled={answeredCount < totalCount}
            className="order-1 w-full sm:order-2 sm:w-auto"
          >
            {wasUpdate ? t('student.form.updateSubmit') : t('student.form.submit')}
          </Button>
        )}
      </div>

      {mutation.isError && (
        <div className="mt-4 flex items-start gap-3 rounded-card border border-danger/30 bg-danger-subtle p-4">
          <AlertCircle size={16} className="mt-0.5 shrink-0 text-danger" />
          <p className="text-sm text-danger">{errorMessage}</p>
        </div>
      )}
    </div>
  );
}
