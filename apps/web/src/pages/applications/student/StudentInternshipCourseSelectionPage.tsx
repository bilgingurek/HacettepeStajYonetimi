import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { BookOpen, BookText } from 'lucide-react';
import { createOrGetDraft, getInternshipOverview, type CourseCode } from '../../../services/internshipApplications';

type CourseKey = CourseCode;

const COURSE_META: Record<CourseKey, { titleKey: string; subtitleKey: string; ects: number; Icon: typeof BookOpen }> = {
  BBM325: {
    titleKey: 'applications:courseSelection.bbm325Title',
    subtitleKey: 'applications:courseSelection.bbm325Subtitle',
    ects: 5,
    Icon: BookOpen,
  },
  BBM425: {
    titleKey: 'applications:courseSelection.bbm425Title',
    subtitleKey: 'applications:courseSelection.bbm425Subtitle',
    ects: 5,
    Icon: BookText,
  },
};

export function StudentInternshipCourseSelectionPage() {
  const navigate = useNavigate();
  const { t } = useTranslation(['applications', 'common']);

  const [selectedCourse, setSelectedCourse] = useState<CourseKey | null>(null);
  const [showError, setShowError] = useState(false);
  const [showEligibilityError, setShowEligibilityError] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [overview, setOverview] = useState<{
    eligible: boolean;
    completed: Set<CourseKey>;
  } | null>(null);
  const [overviewError, setOverviewError] = useState<string | null>(null);

  useEffect(() => {
    if (overview || overviewError) return;

    getInternshipOverview()
      .then((data) => {
        setOverview({
          eligible: data.mandatoryEligibilityStatus === 'ELIGIBLE',
          completed: new Set<CourseKey>(data.completedCourses),
        });
      })
      .catch((e) => setOverviewError(String(e?.message ?? 'serverError')));
  }, [overview, overviewError]);

  function selectAndContinue(course: CourseKey) {
    if (!overview?.eligible) {
      setShowEligibilityError(true);
      return;
    }
    if (overview.completed.has(course)) {
      return;
    }

    setSelectedCourse(course);
    setShowError(false);
    setIsSubmitting(true);
    createOrGetDraft(course)
      .then((draft) => {
        localStorage.setItem('internshipApplications.activeInternshipId', String(draft.internshipId));
        navigate('/student/applications/report-upload');
      })
      .catch(() => setShowEligibilityError(true))
      .finally(() => setIsSubmitting(false));
  }

  return (
    <div className="mx-auto max-w-6xl pb-28">
      {/* Progress header */}
      <div className="mb-10">
        <div className="flex items-end justify-between gap-6">
          <div className="min-w-0">
            <p className="text-micro text-primary">
              {t('applications:stepLabel', { current: 1, total: 3 })}
            </p>
            <h1 className="mt-2 text-h1 text-text-primary">
              {t('applications:courseSelection.pageTitle')}
            </h1>
          </div>

          <p className="text-body-sm text-text-secondary">
            {t('applications:courseSelection.nextStep')}
          </p>
        </div>

        <div className="mt-5 h-2 w-full overflow-hidden rounded-badge bg-surface">
          <div className="h-full w-1/3 bg-primary transition-all" />
        </div>

        <div className="mt-4 flex items-center justify-between">
          <span className="text-caption font-medium text-primary">
            1. {t('applications:steps.selection')}
          </span>
          <span className="text-caption text-text-muted">
            2. {t('applications:steps.documents')}
          </span>
          <span className="text-caption text-text-muted">
            3. {t('applications:steps.review')}
          </span>
        </div>

        {showEligibilityError && (
          <div className="mt-6 rounded-card bg-danger-subtle p-card-padding">
            <p className="text-body-sm font-semibold text-text-primary">
              {t('applications:errors.notEligibleTitle')}
            </p>
            <p className="mt-1 text-body-sm text-text-secondary">
              {t('applications:errors.notEligibleText')}
            </p>
          </div>
        )}
      </div>

      <div className="grid grid-cols-12 gap-6">
        {/* Left column */}
        <div className="col-span-12 space-y-8 lg:col-span-8">
          <section>
            <div className="mb-5 flex items-center gap-3">
              <div className="h-8 w-1 rounded-badge bg-primary" />
              <h2 className="text-h2 text-text-primary">
                {t('applications:courseSelection.sectionTitle')}
              </h2>
            </div>

            <fieldset
              className="grid grid-cols-1 gap-4 sm:grid-cols-2"
              aria-label={t('applications:courseSelection.sectionTitle')}
            >
              {(Object.keys(COURSE_META) as CourseKey[]).map((key) => {
                const { Icon, titleKey, subtitleKey } = COURSE_META[key];
                const isSelected = selectedCourse === key;
                const isCompleted = overview?.completed.has(key) ?? false;
                const isEligible = overview?.eligible ?? false;
                const isDisabled = !isEligible || isCompleted || isSubmitting;

                return (
                  <button
                    key={key}
                    type="button"
                    role="radio"
                    aria-checked={isSelected}
                    onClick={() => {
                      if (!isEligible) {
                        setShowEligibilityError(true);
                        return;
                      }
                      if (isCompleted) return;
                      selectAndContinue(key);
                    }}
                    disabled={isDisabled}
                    className={[
                      'group flex w-full items-center justify-between gap-4 rounded-card bg-card p-card-padding text-left shadow-card transition-all',
                      'focus-visible:outline-none focus-visible:shadow-focus',
                      isDisabled ? 'opacity-70' : '',
                      isSelected ? 'bg-primary-subtle' : 'hover:shadow-md',
                    ].join(' ')}
                  >
                    <div className="flex items-center gap-4">
                      <div className="flex h-12 w-12 items-center justify-center rounded-badge bg-surface text-primary transition-transform group-hover:scale-[1.03]">
                        <Icon size={22} strokeWidth={2} />
                      </div>

                      <div className="min-w-0">
                        <div className="flex flex-wrap items-center gap-2">
                          <p className="text-h4 text-text-primary">
                            {t(titleKey)}
                          </p>
                          {isCompleted && (
                            <span className="rounded-badge bg-success-subtle px-2 py-0.5 text-micro text-success-fg">
                              {t('applications:courseStatus.completed')}
                            </span>
                          )}
                        </div>
                        <p className="mt-1 text-body-sm text-text-secondary">
                          {t(subtitleKey)}
                        </p>
                        {isCompleted && (
                          <p className="mt-1 text-caption text-text-muted">
                            {t('applications:courseStatus.completedHint')}
                          </p>
                        )}
                      </div>
                    </div>

                    <div
                      className={[
                        'flex h-7 w-7 items-center justify-center rounded-badge transition-colors',
                        isSelected ? 'bg-primary text-white' : 'bg-surface text-text-muted',
                      ].join(' ')}
                      aria-hidden="true"
                    >
                      <span className="text-micro font-bold">
                        {isSelected ? '✓' : ''}
                      </span>
                    </div>
                  </button>
                );
              })}
            </fieldset>

            <div className="mt-6 rounded-card bg-surface p-card-padding">
              <p className="text-body-sm text-text-secondary">
                <span className="font-semibold text-text-primary">
                  {t('applications:courseSelection.importantTitle')}
                  {': '}
                </span>
                {t('applications:courseSelection.importantText')}
              </p>
            </div>

            {showError && (
              <div className="mt-4 rounded-card bg-danger-subtle p-4">
                <p className="text-body-sm text-text-primary">
                  {t('applications:errors.selectCourse')}
                </p>
              </div>
            )}

            {overviewError && (
              <div className="mt-4 rounded-card bg-danger-subtle p-4">
                <p className="text-body-sm text-text-primary">
                  {t(`applications:errors.${overviewError}`, overviewError)}
                </p>
              </div>
            )}
          </section>
        </div>

        {/* Right column — Support (System Check removed) */}
        <div className="col-span-12 space-y-6 lg:col-span-4">
          <div className="rounded-card bg-card p-card-padding shadow-card">
            <p className="text-micro text-primary">{t('applications:supportCard.title')}</p>
            <p className="mt-2 text-body-sm text-text-secondary">
              {t('applications:supportCard.description')}
            </p>

            <button
              type="button"
              className="mt-5 w-full rounded-control bg-primary px-control-padding-x py-control-padding-y text-button font-semibold text-white transition-opacity hover:opacity-90"
            >
              {t('applications:supportCard.cta')}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

