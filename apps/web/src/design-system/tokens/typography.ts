/**
 * IWMS Design System — Typography Tokens
 *
 * Single font family: Inter.
 * Scale covers all text roles used in a dashboard/admin platform.
 */

export const fontFamily = {
    sans: "'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif",
    mono: "'JetBrains Mono', 'Fira Code', 'Cascadia Code', monospace",
} as const;

export const fontWeight = {
    regular: 400,
    medium: 500,
    semibold: 600,
    bold: 700,
} as const;

// ---------------------------------------------------------------------------
// Typography Scale
// ---------------------------------------------------------------------------

export interface TypographyStyle {
    fontSize: string;
    lineHeight: string;
    fontWeight: number;
    letterSpacing?: string;
    textTransform?: string;
}

export interface TypographyScale {
    display: TypographyStyle;
    h1: TypographyStyle;
    h2: TypographyStyle;
    h3: TypographyStyle;
    h4: TypographyStyle;
    body: TypographyStyle;
    bodySmall: TypographyStyle;
    label: TypographyStyle;
    caption: TypographyStyle;
    button: TypographyStyle;
    micro: TypographyStyle;
    code: TypographyStyle;
}

export const typographyScale: TypographyScale = {
    /** Large hero / page banner numbers */
    display: {
        fontSize: '2.25rem',   // 36px
        lineHeight: '2.75rem',   // 44px
        fontWeight: fontWeight.bold,
        letterSpacing: '-0.025em',
    },

    /** Primary page title */
    h1: {
        fontSize: '1.875rem',  // 30px
        lineHeight: '2.375rem',  // 38px
        fontWeight: fontWeight.bold,
        letterSpacing: '-0.02em',
    },

    /** Section headings */
    h2: {
        fontSize: '1.5rem',    // 24px
        lineHeight: '2rem',      // 32px
        fontWeight: fontWeight.semibold,
        letterSpacing: '-0.015em',
    },

    /** Sub-section / card headings */
    h3: {
        fontSize: '1.125rem',  // 18px
        lineHeight: '1.75rem',   // 28px
        fontWeight: fontWeight.semibold,
        letterSpacing: '-0.01em',
    },

    /** Smaller card / widget titles */
    h4: {
        fontSize: '1rem',      // 16px
        lineHeight: '1.5rem',    // 24px
        fontWeight: fontWeight.semibold,
    },

    /** Standard body text */
    body: {
        fontSize: '0.875rem',  // 14px
        lineHeight: '1.5rem',    // 24px
        fontWeight: fontWeight.regular,
    },

    /** Secondary / smaller body text */
    bodySmall: {
        fontSize: '0.8125rem', // 13px
        lineHeight: '1.375rem',  // 22px
        fontWeight: fontWeight.regular,
    },

    /** Form labels, table column headers */
    label: {
        fontSize: '0.875rem',  // 14px
        lineHeight: '1.25rem',   // 20px
        fontWeight: fontWeight.medium,
    },

    /** Timestamps, metadata, footnotes */
    caption: {
        fontSize: '0.75rem',   // 12px
        lineHeight: '1.125rem',  // 18px
        fontWeight: fontWeight.regular,
    },

    /** Button text */
    button: {
        fontSize: '0.875rem',  // 14px
        lineHeight: '1.25rem',   // 20px
        fontWeight: fontWeight.medium,
        letterSpacing: '0.005em',
    },

    /** Uppercase micro labels / badges */
    micro: {
        fontSize: '0.6875rem', // 11px
        lineHeight: '1rem',      // 16px
        fontWeight: fontWeight.semibold,
        letterSpacing: '0.06em',
        textTransform: 'uppercase',
    },

    /** Inline code */
    code: {
        fontSize: '0.8125rem',  // 13px
        lineHeight: '1.5rem',
        fontWeight: fontWeight.regular,
    },
};
