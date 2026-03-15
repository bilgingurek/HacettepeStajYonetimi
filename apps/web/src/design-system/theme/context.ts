/**
 * IWMS Design System — Theme Context
 *
 * Provides a React context and hook for consuming the active theme.
 */

import { createContext, useContext } from 'react';
import type { ThemeContextType } from './types';
import { lightTheme } from './light';

// ---------------------------------------------------------------------------
// Context
// ---------------------------------------------------------------------------

export const ThemeContext = createContext<ThemeContextType>({
    theme: lightTheme,
    themeMode: 'light',
    toggleTheme: () => { },
    setTheme: () => { },
});

// ---------------------------------------------------------------------------
// Hook
// ---------------------------------------------------------------------------

/**
 * useTheme
 *
 * Consume the active theme and theme utilities anywhere in the component tree.
 *
 * @example
 * const { themeMode, toggleTheme } = useTheme();
 */
export function useTheme(): ThemeContextType {
    return useContext(ThemeContext);
}
