import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { History } from 'lucide-react';
import { API_BASE_URL } from '../../services/api';

export function StudentDashboardPage() {
    const { t } = useTranslation(['common', 'dashboard']);
    const navigate = useNavigate();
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

            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                <div className="flex items-start justify-between gap-4">
                    <div className="flex items-start gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
                            <History size={18} />
                        </div>
                        <div>
                            <h2 className="text-h3 text-text-primary">
                                {t('dashboard:history.entryTitle')}
                            </h2>
                            <p className="mt-1 text-body-sm text-text-secondary">
                                {t('dashboard:history.entryDesc')}
                            </p>
                        </div>
                    </div>
                    <button
                        type="button"
                        onClick={() => navigate('/student/history')}
                        className="rounded-control bg-primary px-5 py-2 text-body-sm font-semibold text-white hover:bg-primary/90 transition-colors"
                    >
                        {t('dashboard:history.entryButton')}
                    </button>
                </div>
            </div>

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

        </div>
    );
}
