import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ShieldCheck, Users, BookOpen, ChevronRight } from 'lucide-react';
import { RuleEnginePage } from '../../features/rules/pages/RuleEnginePage';

type Tab = 'overview' | 'rules' | 'students';

interface QuickActionProps {
  icon: React.ReactNode;
  title: string;
  desc: string;
  onClick: () => void;
}

function QuickAction({ icon, title, desc, onClick }: QuickActionProps) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="group flex w-full items-center justify-between gap-4 rounded-card bg-card p-card-padding shadow-card border border-border hover:border-primary hover:shadow-md transition-all text-left"
    >
      <div className="flex items-start gap-4">
        <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
          {icon}
        </div>
        <div>
          <p className="text-body-sm font-semibold text-text-primary">{title}</p>
          <p className="mt-0.5 text-caption text-text-muted">{desc}</p>
        </div>
      </div>
      <ChevronRight size={16} className="shrink-0 text-text-muted group-hover:text-primary transition-colors" />
    </button>
  );
}

export function CoordinatorManagementPage() {
  const [activeTab, setActiveTab] = useState<Tab>('overview');
  const navigate = useNavigate();
  const { t } = useTranslation('dashboard');

  const TABS: { id: Tab; label: string; icon: React.ReactNode }[] = [
    { id: 'overview',  label: t('overview'),                    icon: <BookOpen size={16} /> },
    { id: 'rules',     label: t('admin.ruleEngineTitle'),       icon: <ShieldCheck size={16} /> },
    { id: 'students',  label: t('coordinator.studentImportTabTitle'), icon: <Users size={16} /> },
  ];

  return (
    <div className="flex flex-col gap-section-gap">
      {/* Tab bar */}
      <nav className="flex gap-1 rounded-card bg-surface p-1 border border-border w-fit">
        {TABS.map((tab) => (
          <button
            key={tab.id}
            type="button"
            id={`coordinator-tab-${tab.id}`}
            onClick={() => setActiveTab(tab.id)}
            className={[
              'flex items-center gap-2 rounded-control px-4 py-2.5 text-body-sm font-semibold transition-all',
              activeTab === tab.id
                ? 'bg-primary text-white shadow-sm'
                : 'text-text-secondary hover:bg-card hover:text-text-primary',
            ].join(' ')}
          >
            {tab.icon}
            {tab.label}
          </button>
        ))}
      </nav>

      {/* Overview */}
      {activeTab === 'overview' && (
        <div className="space-y-6">
          <div className="rounded-card bg-card p-card-padding shadow-card border border-border">
            <h2 className="text-h3 text-text-primary mb-5">{t('coordinator.managementQuickActionsTitle')}</h2>
            <div className="space-y-3">
              <QuickAction
                icon={<ShieldCheck size={20} />}
                title={t('admin.ruleEngineTitle')}
                desc={t('coordinator.ruleEngineDesc')}
                onClick={() => setActiveTab('rules')}
              />
              <QuickAction
                icon={<Users size={20} />}
                title={t('coordinator.studentImportTabTitle')}
                desc={t('coordinator.studentImportDesc')}
                onClick={() => setActiveTab('students')}
              />
            </div>
          </div>

          <div className="grid gap-content-gap lg:grid-cols-2">
            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
              <div className="flex items-center gap-2 mb-2">
                <ShieldCheck size={16} className="text-primary" />
                <h2 className="text-h4 text-text-primary">{t('coordinator.validationRulesTitle')}</h2>
              </div>
              <p className="text-body-sm text-text-secondary">
                {t('coordinator.validationRulesDesc')}
              </p>
              <button
                type="button"
                onClick={() => setActiveTab('rules')}
                className="mt-3 text-caption font-semibold text-primary hover:underline"
              >
                {t('coordinator.validationRulesBtn')}
              </button>
            </div>

            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
              <div className="flex items-center gap-2 mb-2">
                <Users size={16} className="text-primary" />
                <h2 className="text-h4 text-text-primary">{t('coordinator.studentAccountsTitle')}</h2>
              </div>
              <p className="text-body-sm text-text-secondary">
                {t('coordinator.studentAccountsDesc')}
              </p>
              <button
                type="button"
                onClick={() => setActiveTab('students')}
                className="mt-3 text-caption font-semibold text-primary hover:underline"
              >
                {t('coordinator.studentAccountsBtn')}
              </button>
            </div>
          </div>
        </div>
      )}

      {activeTab === 'rules' && <RuleEnginePage />}

      {activeTab === 'students' && (
        <div className="rounded-card bg-card p-card-padding shadow-card border border-border">
          <h2 className="text-h3 text-text-primary mb-2">{t('coordinator.studentImportTabTitle')}</h2>
          <p className="text-body-sm text-text-secondary mb-5">
            {t('coordinator.studentImportTabDesc')}
          </p>
          <button
            type="button"
            onClick={() => navigate('/coordinator/student-import')}
            className="rounded-control bg-primary px-5 py-2.5 text-body-sm font-semibold text-white hover:bg-primary/90 transition-colors"
          >
            {t('coordinator.openStudentImportBtn')}
          </button>
        </div>
      )}
    </div>
  );
}
