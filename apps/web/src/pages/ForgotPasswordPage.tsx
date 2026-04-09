import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { API_BASE_URL } from '../services/api';
import { Button } from '../components/Button';
import { InputField } from '../components/InputField';
import { AuthLayout } from '../components/layout/AuthLayout';

const schema = z.object({
  email: z.string().email({ message: 'Invalid email address' }),
});

type FormData = z.infer<typeof schema>;

export function ForgotPasswordPage(){
  const { t } = useTranslation(['auth']);
  const navigate = useNavigate();
  const [sent, setSent] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    getValues,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({ resolver: zodResolver(schema) });

  async function onSubmit(data: FormData) {
    setServerError(null);
    try {
      const res = await fetch(`${API_BASE_URL}/api/auth/forgot-password`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: data.email }),
      });
      const body = await res.json().catch(() => null);

      if (!res.ok) {
        console.log('Forgot-password failed:', res.status, body);
        setServerError(body?.message || t('auth:serverError'));
        return;
      }

      setSent(true);
    } catch {
      setServerError(t('auth:serverError'));
    }
  }

  return (
    <AuthLayout>
      {sent ? (
        <>
          <div className="text-center">
            <div className="text-[2.5rem] mb-3">📧</div>
            <h2 className="text-h3 text-text-primary mb-2">{t('auth:checkYourEmail')}</h2>
            <p className="text-body text-text-muted leading-normal">
              {t('auth:resetLinkSent')} <strong className="text-text-primary">{getValues('email')}</strong>
            </p>
          </div>
          <Button variant="secondary" fullWidth onClick={() => navigate('/login')}>
            {t('auth:backToLogin')}
          </Button>
        </>
      ) : (
        <>
          <div>
            <h2 className="text-h3 text-text-primary mb-1">{t('auth:forgotPasswordTitle')}</h2>
            <p className="text-body text-text-muted leading-normal">{t('auth:forgotPasswordDesc')}</p>
          </div>

          <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-form-field-gap" noValidate>
            <InputField
              label={t('auth:universityEmail')}
              type="email"
              placeholder="name@university.edu"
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
              {t('auth:sendResetLink')}
            </Button>
          </form>

          <button
            type="button"
            onClick={() => navigate('/login')}
            className="bg-transparent border-none text-text-muted text-body cursor-pointer font-sans text-center p-0"
          >
            ← {t('auth:backToLogin')}
          </button>
        </>
      )}
    </AuthLayout>
  );
}
