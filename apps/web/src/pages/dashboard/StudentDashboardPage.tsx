import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useLocation } from 'react-router-dom';
import i18n from '../../i18n/i18n';
import { ChevronDown } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { API_BASE_URL } from '../../services/api';
import { getActiveFaqs } from '../../services/faq';
import { useAuth } from '../../features/auth/useAuth';
import type { FaqResponse } from '../../types/faq';

function FaqItem({ faq, index }: { faq: FaqResponse; index: number }) {
    const [open, setOpen] = useState(false);
    const ref = useRef<HTMLDivElement>(null);
    const [visible, setVisible] = useState(false);

    useEffect(() => {
        const timeout = setTimeout(() => setVisible(true), index * 80);
        return () => clearTimeout(timeout);
    }, [index]);

    const isTr = i18n.language?.startsWith('tr');
    const question = isTr && faq.questionTr ? faq.questionTr : faq.question;
    const answer   = isTr && faq.answerTr   ? faq.answerTr   : faq.answer;

    return (
        <div
            ref={ref}
            style={{
                opacity: visible ? 1 : 0,
                transform: visible ? 'translateY(0)' : 'translateY(16px)',
                transition: `opacity 0.35s ease ${index * 0.06}s, transform 0.35s ease ${index * 0.06}s`,
            }}
            className="bg-card rounded-card border border-border shadow-card overflow-hidden"
        >
            <button
                type="button"
                onClick={() => setOpen((v) => !v)}
                className="w-full flex items-center justify-between px-6 py-5 text-left cursor-pointer bg-transparent border-none"
            >
                <span className={`text-body font-semibold transition-colors duration-150 pr-4 ${open ? 'text-primary' : 'text-text-primary'}`}>
                    {question}
                </span>
                <ChevronDown
                    size={20}
                    className="text-text-muted flex-shrink-0 transition-transform duration-300"
                    style={{ transform: open ? 'rotate(180deg)' : 'rotate(0deg)', color: open ? 'var(--color-primary)' : undefined }}
                />
            </button>

            <div
                style={{
                    maxHeight: open ? '500px' : '0px',
                    overflow: 'hidden',
                    transition: 'max-height 0.3s ease',
                }}
            >
                <div className="px-6 pb-5 pt-1 text-body text-text-secondary leading-relaxed border-t border-border">
                    {answer}
                </div>
            </div>
        </div>
    );
}

export function StudentDashboardPage() {
    const { t } = useTranslation(['common', 'dashboard', 'admin']);
    const { token } = useAuth();
    const location = useLocation();
    const [message, setMessage] = useState<string | null>(null);

    useEffect(() => {
        fetch(`${API_BASE_URL}/api/health`)
            .then((res) => {
                if (!res.ok) throw new Error('Network error');
                return res.json();
            })
            .then((data) => setMessage(`${data.service}: ${data.status}`))
            .catch(() => setMessage(t('common:backendError')));
    }, [t]);

    useEffect(() => {
        if (location.hash === '#faq-section') {
            setTimeout(() => {
                document.getElementById('faq-section')?.scrollIntoView({ behavior: 'smooth' });
            }, 100);
        }
    }, [location.hash]);

    const { data: faqs, isLoading: faqsLoading } = useQuery({
        queryKey: ['active-faqs'],
        queryFn: () => getActiveFaqs(token!),
        enabled: !!token,
    });

    return (
        <div className="space-y-6">
            <section>
                <h1 className="text-h1 text-text-primary">
                    {t('dashboard:welcomeBack', { name: 'Student' })}
                </h1>
                <p className="mt-1 text-body-sm text-text-secondary">
                    {t('dashboard:subtitle')}
                </p>
            </section>

            <div className="grid grid-cols-3 gap-6">
                <div className="col-span-2 space-y-6">
                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">
                            {t('dashboard:backendStatus')}
                        </h2>
                        <p className="mt-2 text-body text-text-secondary">
                            {message ?? t('common:loading')}
                        </p>
                    </div>

                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">Internship Application</h2>
                        <p className="mt-2 text-body text-text-secondary">
                            Create, edit and submit your internship application from here.
                        </p>
                    </div>
                </div>

                <div className="space-y-6">
                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">
                            {t('dashboard:quickActions')}
                        </h2>
                        <p className="mt-2 text-body-sm text-text-secondary">
                            {t('dashboard:quickActionsDesc')}
                        </p>
                    </div>

                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">
                            {t('dashboard:deadlinesAlerts')}
                        </h2>
                        <p className="mt-2 text-body-sm text-text-secondary">
                            {t('dashboard:deadlinesAlertsDesc')}
                        </p>
                    </div>
                </div>
            </div>

            {/* FAQ Section */}
            {(faqsLoading || (faqs && faqs.length > 0)) && (
                <section id="faq-section" className="pt-4">
                    <div className="mb-5">
                        <span className="text-micro text-primary uppercase tracking-widest font-semibold">
                            {t('admin:studentFaq.supportCenter')}
                        </span>
                        <h2 className="text-h2 text-text-primary mt-1">
                            {t('admin:studentFaq.title')}
                        </h2>
                        <p className="mt-1 text-body-sm text-text-secondary">
                            {t('admin:studentFaq.subtitle')}
                        </p>
                    </div>

                    {faqsLoading && (
                        <p className="text-body text-text-muted">{t('common:loading')}</p>
                    )}

                    <div className="space-y-3 max-w-3xl">
                        {faqs?.map((faq, i) => (
                            <FaqItem key={faq.id} faq={faq} index={i} />
                        ))}
                    </div>
                </section>
            )}
        </div>
    );
}
