/**
 * IWMS Design System — Border Radius Tokens
 */

export const radius = {
    none: '0px',
    sm: '4px',
    md: '6px',
    lg: '8px',   // buttons, inputs, nav items
    xl: '12px',  // cards, modals, panels
    '2xl': '16px',  // large surfaces
    '3xl': '20px',  // hero panels
    full: '9999px',// pills, badges, avatars
} as const;

/** Semantic aliases for common use-cases */
export const semanticRadius = {
    control: radius.lg,    // 8px  — buttons, inputs, dropdowns
    card: radius.xl,    // 12px — card components
    badge: radius.full,  // 9999px — status badges, pills
    modal: radius.xl,    // 12px — modal / dialog
    tooltip: radius.md,    // 6px  — tooltips
    avatar: radius.full,  // full circle
    tag: radius.md,    // 6px  — small tags
} as const;

export type RadiusKey = keyof typeof radius;
