import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ShieldCheck, Users, BookOpen, ChevronRight } from 'lucide-react';
import { RuleEnginePage } from '../../features/rules/pages/RuleEnginePage';

type Tab = 'overview' | 'rules' | 'students';

interface TabConfig {
  id: Tab;
  labelKey: string;
  icon: React.ReactNode;
  descKey: string;
}

const TABS: TabConfig[] = [
  {
    id: 'overview',
    labelKey: 'management.tabs.overview.label',
    icon: <BookOpen size={16} />,
    descKey: 'management.tabs.overview.desc',
  },
  {
    id: 'rules',
    labelKey: 'management.tabs.rules.label',
    icon: <ShieldCheck size={16} />,
    descKey: 'management.tabs.rules.desc',
  },
  {
    id: 'students',
    labelKey: 'management.tabs.students.label',
    icon: <Users size={16} />,
    descKey: 'management.tabs.students.desc',
  },
];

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

export function AdminManagementPage() {
  const { t } = useTranslation(['admin']);
  const [activeTab, setActiveTab] = useState<Tab>('overview');
  const navigate = useNavigate();

  return (
    <div className="flex flex-col gap-section-gap">
      {/* Page header */}
      <section>
        <h1 className="text-h1 text-text-primary">{t('admin:management.title')}</h1>
        <p className="mt-1 text-body-sm text-text-secondary">
          {t('admin:management.subtitle')}
        </p>
      </section>

      {/* Tab bar */}
      <nav className="flex gap-1 rounded-card bg-surface p-1 border border-border w-fit">
        {TABS.map((tab) => (
          <button
            key={tab.id}
            type="button"
            id={`admin-tab-${tab.id}`}
            onClick={() => setActiveTab(tab.id)}
            className={[
              'flex items-center gap-2 rounded-control px-4 py-2.5 text-body-sm font-semibold transition-all',
              activeTab === tab.id
                ? 'bg-primary text-white shadow-sm'
                : 'text-text-secondary hover:bg-card hover:text-text-primary',
            ].join(' ')}
          >
            {tab.icon}
            {t(`admin:${tab.labelKey}`)}
          </button>
        ))}
      </nav>

      {/* Tab content */}
      {activeTab === 'overview' && (
        <div className="space-y-6">
          <div className="rounded-card bg-card p-card-padding shadow-card border border-border">
            <h2 className="text-h3 text-text-primary mb-1">{t('admin:management.quickActions.title')}</h2>
            <p className="text-body-sm text-text-muted mb-5">
              {t('admin:management.quickActions.subtitle')}
            </p>
            <div className="space-y-3">
              <QuickAction
                icon={<ShieldCheck size={20} />}
                title={t('admin:management.infoCards.ruleEngine.title')}
                desc={t('admin:management.infoCards.ruleEngine.desc')}
                onClick={() => setActiveTab('rules')}
              />
              <QuickAction
                icon={<Users size={20} />}
                title={t('admin:management.infoCards.studentImport.title')}
                desc={t('admin:management.infoCards.studentImport.desc')}
                onClick={() => setActiveTab('students')}
              />
            </div>
          </div>

          {/* Info cards */}
          <div className="grid gap-content-gap lg:grid-cols-3">
            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
              <div className="flex items-center gap-2 mb-2">
                <ShieldCheck size={16} className="text-primary" />
                <h2 className="text-h4 text-text-primary">{t('admin:management.infoCards.ruleEngine.title')}</h2>
              </div>
              <p className="text-body-sm text-text-secondary">
                {t('admin:management.infoCards.ruleEngine.desc')}
              </p>
              <button
                type="button"
                onClick={() => setActiveTab('rules')}
                className="mt-3 text-caption font-semibold text-primary hover:underline"
              >
                {t('admin:management.infoCards.ruleEngine.action')}
              </button>
            </div>

            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
              <div className="flex items-center gap-2 mb-2">
                <Users size={16} className="text-primary" />
                <h2 className="text-h4 text-text-primary">{t('admin:management.infoCards.studentImport.title')}</h2>
              </div>
              <p className="text-body-sm text-text-secondary">
                {t('admin:management.infoCards.studentImport.desc')}
              </p>
              <button
                type="button"
                onClick={() => setActiveTab('students')}
                className="mt-3 text-caption font-semibold text-primary hover:underline"
              >
                {t('admin:management.infoCards.studentImport.action')}
              </button>
            </div>

            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
              <div className="flex items-center gap-2 mb-2">
                <BookOpen size={16} className="text-primary" />
                <h2 className="text-h4 text-text-primary">{t('admin:management.infoCards.audit.title')}</h2>
              </div>
              <p className="text-body-sm text-text-secondary">
                {t('admin:management.infoCards.audit.desc')}
              </p>
              <button
                type="button"
                onClick={() => navigate('/admin/notifications/create')}
                className="mt-3 text-caption font-semibold text-primary hover:underline"
              >
                {t('admin:management.infoCards.audit.action')}
              </button>
            </div>
          </div>
        </div>
      )}

      {activeTab === 'rules' && <RuleEnginePage />}

      {activeTab === 'students' && (
        <div className="rounded-card bg-card p-card-padding shadow-card border border-border">
          <h2 className="text-h3 text-text-primary mb-2">{t('admin:management.studentManagement.title')}</h2>
          <p className="text-body-sm text-text-secondary mb-5">
            {t('admin:management.studentManagement.desc')}
          </p>
          <button
            type="button"
            onClick={() => navigate('/admin/student-import')}
            className="rounded-control bg-primary px-5 py-2.5 text-body-sm font-semibold text-white hover:bg-primary/90 transition-colors"
          >
            {t('admin:management.studentManagement.action')}
          </button>
        </div>
      )}
    </div>
  );
}

