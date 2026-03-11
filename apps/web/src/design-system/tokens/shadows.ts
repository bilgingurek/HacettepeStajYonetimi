/**
 * IWMS Design System — Shadow Tokens
 *
 * Philosophy: shadows should be subtle and functional.
 * No dramatic floating effects. Cards sit on the page calmly.
 *
 * NOTE: Focus ring and dark-mode shadows are defined exclusively in
 * `styles/theme.css` as `--shadow-focus` and `--shadow-card` (with dark
 * overrides). Do not add brand color references here — CSS vars handle
 * the theme-aware values.
 */

export const shadows = {
    none: 'none',

    /** Hairline lift — small elements, disabled states */
    xs: '0 1px 2px 0 rgba(0, 0, 0, 0.04)',

    /** Subtle lift — table row hover, small controls */
    sm: '0 1px 3px 0 rgba(0, 0, 0, 0.07), 0 1px 2px -1px rgba(0, 0, 0, 0.05)',

    /** Default card shadow */
    card: '0 1px 4px 0 rgba(0, 0, 0, 0.07), 0 2px 8px -2px rgba(0, 0, 0, 0.05)',

    /** Elevated card / dropdown */
    md: '0 4px 12px -2px rgba(0, 0, 0, 0.08), 0 2px 6px -2px rgba(0, 0, 0, 0.05)',

    /** Modals, dialogs */
    lg: '0 8px 24px -4px rgba(0, 0, 0, 0.10), 0 4px 10px -4px rgba(0, 0, 0, 0.06)',

    /** Popovers, command palettes */
    xl: '0 16px 40px -6px rgba(0, 0, 0, 0.12), 0 8px 16px -6px rgba(0, 0, 0, 0.07)',

    /** Inner shadow for pressed / inset states */
    inner: 'inset 0 1px 3px 0 rgba(0, 0, 0, 0.08)',

    /**
     * Focus ring — use via CSS var `var(--shadow-focus)`.
     * The value adapts per theme (indigo in light, lighter indigo in dark).
     * Defined in theme.css, referenced here for documentation only.
     */
    focusRing: 'var(--shadow-focus)',
} as const;

export type ShadowKey = keyof typeof shadows;
