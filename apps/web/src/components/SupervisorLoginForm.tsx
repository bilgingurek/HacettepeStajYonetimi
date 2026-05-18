import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../features/auth/useAuth';
import { requestSupervisorCode, supervisorLogin } from '../services/auth'; // Bunları auth service'e eklemelisin
import { Button } from './Button';
import { InputField } from './InputField';
import type { RoleName } from '../types/auth';

// Supervisor için sadece Email ve OTP geçerli
const supervisorSchema = z.object({
  email: z.string().email({ message: 'Invalid email address' }),
  verificationCode: z.string().optional(), // Başta boş olabilir
});

type SupervisorFormData = z.infer<typeof supervisorSchema>;

export function SupervisorLoginForm() {
  const { t } = useTranslation(['auth']);
  const { login, user } = useAuth();
  const navigate = useNavigate();
  
  const [serverError, setServerError] = useState<string | null>(null);
  const [isOtpSent, setIsOtpSent] = useState(false); // İkinci aşamaya geçiş kontrolü
  const [pendingRoute, setPendingRoute] = useState<string | null>(null);
  const [isResending, setIsResending] = useState(false);
  const [resendStatus, setResendStatus] = useState<'success' | 'error' | null>(null);

  useEffect(() => {
    if (user && pendingRoute) {
      navigate(pendingRoute, { replace: true });
      Promise.resolve().then(() => setPendingRoute(null));
    }
  }, [user, pendingRoute, navigate]);

  const {
    register,
    handleSubmit,
    getValues,
    formState: { errors, isSubmitting },
  } = useForm<SupervisorFormData>({ 
    resolver: zodResolver(supervisorSchema),
    defaultValues: { email: '', verificationCode: '' }
  });

  // AŞAMA 1 & 2 Yönetimi
  async function onSubmit(data: SupervisorFormData) {
    setServerError(null);
    setResendStatus(null);
    try {
      if (!isOtpSent) {
        // 1. ADIM: Email gönder ve kod talep et
        await requestSupervisorCode(data.email);
        setIsOtpSent(true);
      } else {
        // 2. ADIM: Email + OTP ile login ol
        if (!data.verificationCode) return;
        
        const res = await supervisorLogin(data.email, data.verificationCode);
        setPendingRoute('/supervisor/dashboard');
        
        login(res.token, {
          userId: res.userId,
          email: res.email,
          displayName: res.displayName,
          roles: res.roles as RoleName[],
        });
      }
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'serverError';
      setServerError(t(`auth:${msg}`, { defaultValue: t('auth:serverError') }));
    }
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-form-field-gap" noValidate>
      
      {/* EMAIL ALANI: Her iki aşamada da görünür ancak OTP gönderildikten sonra disabled olur */}
      <InputField
        label={t('auth:companyEmail')}
        type="email"
        placeholder="name@company.com"
        error={errors.email?.message}
        readOnly={isOtpSent} // OTP gönderildiyse maili değiştirmesin
        {...register('email')}
      />

      {/* OTP ALANI: Sadece email başarıyla gönderildiyse görünür */}
      {isOtpSent && (
        <InputField
          label={t('auth:verificationCode')}
          type="text"
          placeholder="123456"
          error={errors.verificationCode?.message}
          autoFocus
          {...register('verificationCode', { required: isOtpSent })}
          labelRight={
            <button
              type="button"
              disabled={isResending}
              onClick={async () => {
                if (isResending) return;
                setIsResending(true);
                setResendStatus(null);
                try {
                  await requestSupervisorCode(getValues('email'));
                  setResendStatus('success');
                } catch {
                  setResendStatus('error');
                } finally {
                  setIsResending(false);
                }
              }}
              className="bg-transparent border-none text-primary text-body-sm font-medium cursor-pointer p-0 font-sans disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-1"
            >
              {isResending && <span className="inline-block w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />}
              {t('auth:resendCode')}
            </button>
          }
        />
      )}

      {resendStatus === 'success' && (
        <div className="bg-success-subtle border border-success-border rounded-control px-[14px] py-[10px] text-body text-success-fg font-sans text-center">
          {t('auth:codeResent')}
        </div>
      )}

      {resendStatus === 'error' && (
        <div className="bg-danger-subtle border border-danger-border rounded-control px-[14px] py-[10px] text-body text-danger-fg font-sans text-center">
          {t('auth:codeResendFailed')}
        </div>
      )}

      {serverError && (
        <div className="bg-danger-subtle border border-danger-border rounded-control px-[14px] py-[10px] text-body text-danger-fg font-sans">
          {serverError}
        </div>
      )}

      <Button variant="primary" fullWidth type="submit" loading={isSubmitting}>
        {!isOtpSent ? t('auth:sendCode') : t('auth:verifyAndSignIn')}
      </Button>

      {isOtpSent && (
        <button
          type="button"
          onClick={() => {
            setIsOtpSent(false);
            setResendStatus(null);
          }}
          className="bg-transparent border-none text-text-muted text-body cursor-pointer font-sans text-center p-0"
        >
          ← {t('auth:changeEmail')}
        </button>
      )}
    </form>
  );
}