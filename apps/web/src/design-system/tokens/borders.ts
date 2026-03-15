/**
 * IWMS Design System — Border Tokens
 *
 * Borders use CSS custom properties rather than hardcoded colors
 * so they automatically adapt to the active theme.
 */

export const borderWidth = {
    none: '0px',
    thin: '1px',
    default: '1px',
    medium: '2px',
    thick: '3px',
} as const;

export const borderStyle = {
    solid: 'solid',
    dashed: 'dashed',
    dotted: 'dotted',
    none: 'none',
} as const;

/**
 * Semantic border token references.
 * Values use CSS custom properties so they resolve to the correct
 * theme color at runtime.
 */
export const borders = {
    /** Standard element border — cards, inputs, panels */
    default: `${borderWidth.thin} ${borderStyle.solid} var(--color-border)`,

    /** Stronger emphasis border */
    strong: `${borderWidth.thin} ${borderStyle.solid} var(--color-border-strong)`,

    /** Focus outline for interactive elements */
    focus: `${borderWidth.medium} ${borderStyle.solid} var(--color-primary)`,

    /** Dashed placeholder borders */
    dashed: `${borderWidth.thin} ${borderStyle.dashed} var(--color-border)`,

    /** No border */
    none: borderStyle.none,

    // Status borders
    success: `${borderWidth.thin} ${borderStyle.solid} var(--color-success-border)`,
    warning: `${borderWidth.thin} ${borderStyle.solid} var(--color-warning-border)`,
    danger: `${borderWidth.thin} ${borderStyle.solid} var(--color-danger-border)`,
    info: `${borderWidth.thin} ${borderStyle.solid} var(--color-info-border)`,
} as const;

export type BorderKey = keyof typeof borders;
