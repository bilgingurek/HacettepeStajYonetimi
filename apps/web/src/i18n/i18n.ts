import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import LanguageDetector from 'i18next-browser-languagedetector';

// ─── English Resources ────────────────────────────────────────────────────────
import enCommon from './en/common.json';
import enAuth from './en/auth.json';
import enDashboard from './en/dashboard.json';
import enStudentImport from './en/studentImport.json';
import enApplications from './en/applications.json';
import enAdmin from './en/admin.json';
import enStatistics from './en/statistics.json';
import enCompanies from './en/companies.json';
import enDeadlines from './en/deadlines.json';
import enAdvertisements from './en/advertisements.json';
import enProfile from './en/profile.json';
import enSurvey from './en/survey.json';

// ─── Turkish Resources ────────────────────────────────────────────────────────
import trCommon from './tr/common.json';
import trAuth from './tr/auth.json';
import trDashboard from './tr/dashboard.json';
import trStudentImport from './tr/studentImport.json';
import trApplications from './tr/applications.json';
import trAdmin from './tr/admin.json';
import trStatistics from './tr/statistics.json';
import trCompanies from './tr/companies.json';
import trDeadlines from './tr/deadlines.json';
import trAdvertisements from './tr/advertisements.json';

import trProfile from './tr/profile.json';
import trSurvey from './tr/survey.json';

// ─── i18n Configuration ───────────────────────────────────────────────────────

i18n
    // Detect user language from localStorage ('i18nextLng'), then browser
    .use(LanguageDetector)
    // Pass the i18n instance to react-i18next
    .use(initReactI18next)
    .init({
        // Bundled resources (no lazy loading needed at this scale)
        resources: {
            en: {
                common: enCommon,
                auth: enAuth,
                dashboard: enDashboard,
                studentImport: enStudentImport,
                applications: enApplications,
                admin: enAdmin,
                statistics: enStatistics,
                companies: enCompanies,
                deadlines: enDeadlines,
                advertisements: enAdvertisements,
                profile: enProfile,
                survey: enSurvey,
            },
            tr: {
                common: trCommon,
                auth: trAuth,
                dashboard: trDashboard,
                studentImport: trStudentImport,
                applications: trApplications,
                admin: trAdmin,
                statistics: trStatistics,
                companies: trCompanies,
                deadlines: trDeadlines,
                advertisements: trAdvertisements,
                profile: trProfile,
                survey: trSurvey,
            },
        },
        // Fallback when a translation key is missing
        fallbackLng: 'en',
        // Supported languages
        supportedLngs: ['en', 'tr'],
        // LanguageDetector options: store chosen language in localStorage under 'i18nextLng'
        detection: {
            order: ['localStorage', 'navigator'],
            caches: ['localStorage'],
            lookupLocalStorage: 'i18nextLng',
        },
        // Namespace separator: 'auth.login' → namespace 'auth', key 'login'
        defaultNS: 'common',
        ns: ['common', 'auth', 'dashboard', 'applications', 'studentImport', 'admin', 'statistics', 'companies', 'deadlines', 'advertisements', 'profile', 'survey'],
        interpolation: {
            // React already escapes values — no need for i18next to double-escape
            escapeValue: false,
        },
    });

export default i18n;
