/**
 * IWMS Design System — Theme Provider
 *
 * Responsibilities:
 *   1. Read initial theme from localStorage (falls back to system preference)
 *   2. Apply `data-theme="light|dark"` attribute on <html>
 *   3. Persist theme choice in localStorage
 *   4. Expose toggle/set API through ThemeContext
 *
 * NOTE: Color values are NOT injected via JavaScript.
 * The `[data-theme]` attribute triggers the CSS custom property blocks
 * defined in `styles/theme.css`, which is the single source of truth
 * for all color tokens. No TS/CSS dual-source-of-truth risk.
 */

import {
    useCallback,
    useEffect,
    useMemo,
    useState,
    type ReactNode,
} from 'react';

import { ThemeContext } from './context';
import { lightTheme } from './light';
import { darkTheme } from './dark';
import type { Theme, ThemeMode } from './types';

// ---------------------------------------------------------------------------
// localStorage key
// ---------------------------------------------------------------------------

const STORAGE_KEY = 'iwms-theme';

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

function getSystemPreference(): ThemeMode {
    if (typeof window === 'undefined') return 'light';
    return window.matchMedia('(prefers-color-scheme: dark)').matches
        ? 'dark'
        : 'light';
}

function getStoredTheme(): ThemeMode | null {
    try {
        const stored = localStorage.getItem(STORAGE_KEY);
        if (stored === 'light' || stored === 'dark') return stored;
        return null;
    } catch {
        return null;
    }
}

function resolveTheme(mode: ThemeMode): Theme {
    return mode === 'dark' ? darkTheme : lightTheme;
}

// ---------------------------------------------------------------------------
// Provider
// ---------------------------------------------------------------------------

interface ThemeProviderProps {
    children: ReactNode;
    /** Override initial theme (useful for testing). Defaults to stored / system preference. */
    defaultTheme?: ThemeMode;
}

export function ThemeProvider({ children, defaultTheme }: ThemeProviderProps) {
    const [themeMode, setThemeMode] = useState<ThemeMode>(() => {
        return defaultTheme ?? getStoredTheme() ?? getSystemPreference();
    });

    // Apply data-theme attribute on <html> — CSS [data-theme] selectors in
    // theme.css handle all color var resolution automatically.
    useEffect(() => {
        document.documentElement.setAttribute('data-theme', themeMode);

        try {
            localStorage.setItem(STORAGE_KEY, themeMode);
        } catch {
            // Storage may be unavailable in some environments
        }
    }, [themeMode]);

    const toggleTheme = useCallback(() => {
        setThemeMode((prev) => (prev === 'light' ? 'dark' : 'light'));
    }, []);

    const setTheme = useCallback((mode: ThemeMode) => {
        setThemeMode(mode);
    }, []);

    const theme = useMemo(() => resolveTheme(themeMode), [themeMode]);

    const contextValue = useMemo(
        () => ({ theme, themeMode, toggleTheme, setTheme }),
        [theme, themeMode, toggleTheme, setTheme],
    );

    return (
        <ThemeContext.Provider value={contextValue}>
            {children}
        </ThemeContext.Provider>
    );
}
