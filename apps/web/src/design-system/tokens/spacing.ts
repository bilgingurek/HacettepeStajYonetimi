/**
 * IWMS Design System — Spacing Tokens
 *
 * Base unit: 4px. Scale is expressed in px strings.
 * Semantic aliases map common layout patterns to numeric values.
 */

// ---------------------------------------------------------------------------
// Numeric Scale (4px base unit)
// ---------------------------------------------------------------------------

export const spacing = {
    0: '0px',
    0.5: '2px',
    1: '4px',
    1.5: '6px',
    2: '8px',
    2.5: '10px',
    3: '12px',
    4: '16px',
    5: '20px',
    6: '24px',
    7: '28px',
    8: '32px',
    9: '36px',
    10: '40px',
    12: '48px',
    14: '56px',
    16: '64px',
    20: '80px',
    24: '96px',
} as const;

// ---------------------------------------------------------------------------
// Semantic Aliases
// ---------------------------------------------------------------------------

export const semanticSpacing = {
    // Control internals
    controlPaddingX: spacing[4],   // 16px — button / input horizontal padding
    controlPaddingY: spacing[2],   // 8px  — button / input vertical padding
    controlGap: spacing[2],   // 8px  — gap between icon + label inside control

    // Component internals
    cardPadding: spacing[6],   // 24px — card inner padding
    cardGap: spacing[4],   // 16px — gap between card sections
    sidebarWidth: '256px',

    // Layout
    pagePaddingX: spacing[8],   // 32px — page horizontal padding
    pagePaddingY: spacing[6],   // 24px — page top/bottom padding
    sectionGap: spacing[8],   // 32px — vertical gap between page sections
    contentGap: spacing[6],   // 24px — gap between content items in a section

    // Form
    formFieldGap: spacing[5],   // 20px — vertical gap between form fields
    formLabelGap: spacing[1.5], // 6px  — gap between label and input

    // Navigation
    navItemPaddingX: spacing[3],   // 12px
    navItemPaddingY: spacing[2],   // 8px
    navGap: spacing[0.5], // 2px  — gap between nav items
} as const;

export type SpacingKey = keyof typeof spacing;
export type SemanticSpacingKey = keyof typeof semanticSpacing;
