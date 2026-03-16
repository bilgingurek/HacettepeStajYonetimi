/**
 * IWMS Design System — Theme Types
 */

// ---------------------------------------------------------------------------
// Theme mode
// ---------------------------------------------------------------------------

export type ThemeMode = 'light' | 'dark';

// ---------------------------------------------------------------------------
// Full theme object
//
// NOTE: Color values are NOT stored here. They live exclusively in
// `styles/theme.css` as CSS custom properties ([data-theme] selectors).
// This eliminates any dual-source-of-truth risk between TypeScript and CSS.
// Components consume colors via `var(--color-*)` or Tailwind semantic classes.
// ---------------------------------------------------------------------------

export interface Theme {
    mode: ThemeMode;
}

// ---------------------------------------------------------------------------
// Context shape
// ---------------------------------------------------------------------------

export interface ThemeContextType {
    /** Current resolved theme object */
    theme: Theme;
    /** Current theme mode string */
    themeMode: ThemeMode;
    /** Toggle between light and dark */
    toggleTheme: () => void;
    /** Explicitly set the theme mode */
    setTheme: (mode: ThemeMode) => void;
}
