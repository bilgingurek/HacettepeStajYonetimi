import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { initiateLogin } from '../services/auth';
import { Button } from '../components/Button';
import { InputField } from '../components/InputField';
import { AuthLayout } from '../components/layout/AuthLayout';

const schema = z.object({
  email: z.string().email({ message: 'Invalid email address' }),
});

type FormData = z.infer<typeof schema>;

export function RegisterPage() {
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();
  const [sent, setSent] = useState(false);
  const [submittedEmail, setSubmittedEmail] = useState('');
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({ resolver: zodResolver(schema) });

  async function onSubmit(data: FormData) {
    setServerError(null);
    try {
      await initiateLogin(data.email);
      setSubmittedEmail(data.email);
      setSent(true);
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : '';
      const msg = message === 'userNotFound' ? 'auth:userNotFound' : 'auth:serverError';
      setServerError(t(msg));
    }
  }

  return (
    <AuthLayout subtitle={t('auth:registerSubtitle')} showControls>
      {sent ? (
        <>
          <div className="text-center">
            <div className="text-[2.5rem] mb-3">📧</div>
            <h2 className="text-h3 text-text-primary mb-2">{t('auth:checkYourEmail')}</h2>
            <p className="text-body text-text-muted leading-normal">
              {t('auth:activationEmailSent')}{' '}
              <strong className="text-text-primary">{submittedEmail}</strong>
            </p>
          </div>

          <Button
            variant="secondary"
            fullWidth
            type="button"
            onClick={async () => {
              try { await initiateLogin(submittedEmail); } catch { /* silent */ }
            }}
          >
            {t('auth:resendActivation')}
          </Button>

          <button
            type="button"
            onClick={() => navigate('/login')}
            className="bg-transparent border-none text-primary hover:text-primary-hover text-body cursor-pointer font-sans text-center p-0 font-medium transition-colors duration-150"
          >
            ← {t('auth:backToLogin')}
          </button>
        </>
      ) : (
        <>
          <div>
            <h2 className="text-h3 text-text-primary mb-1">{t('auth:registerTitle')}</h2>
          </div>

          <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-form-field-gap" noValidate>
            <InputField
              label={t('auth:universityEmail')}
              type="email"
              placeholder="name@hacettepe.edu.tr"
              error={errors.email?.message}
              autoComplete="email"
              {...register('email')}
            />

            {serverError && (
              <div className="bg-danger-subtle border border-danger-border rounded-control px-[14px] py-[10px] text-body text-danger-fg">
                {serverError}
              </div>
            )}

            <Button variant="primary" fullWidth type="submit" loading={isSubmitting}>
              {t('auth:registerButton')}
            </Button>
          </form>

          <button
            type="button"
            onClick={() => navigate('/login')}
            className="bg-transparent border-none text-primary hover:text-primary-hover text-body cursor-pointer font-sans text-center p-0 font-medium transition-colors duration-150"
          >
            {t('auth:alreadyHaveAccount')}
          </button>
        </>
      )}
    </AuthLayout>
  );
}
