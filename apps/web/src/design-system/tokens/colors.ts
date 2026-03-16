/**
 * IWMS Design System — Color Tokens
 *
 * Structure:
 *   1. Raw palette  — exact hex values, never used directly in components
 *   2. Semantic tokens — named by role, consumed by theme definitions
 */

// ---------------------------------------------------------------------------
// 1. Raw Palette
// ---------------------------------------------------------------------------

export const palette = {
  // Brand (Indigo)
  indigo: {
    50:  '#eef2ff',
    100: '#e0e7ff',
    200: '#c7d2fe',
    300: '#a5b4fc',
    400: '#818cf8',
    500: '#6366f1',
    600: '#4f46e5',
    700: '#3830A1', // brand primary
    800: '#2d27a0',
    900: '#1e1b78',
    950: '#13104e',
  },

  // Slate (neutrals)
  slate: {
    50:  '#f8fafc',
    100: '#f1f5f9',
    200: '#e2e8f0',
    300: '#cbd5e1',
    400: '#94a3b8',
    500: '#64748b',
    600: '#475569',
    700: '#334155',
    800: '#1e293b',
    900: '#0f172a',
    950: '#020617',
  },

  // Green (success)
  green: {
    50:  '#f0fdf4',
    100: '#dcfce7',
    500: '#22c55e',
    600: '#16a34a',
    700: '#15803d',
  },

  // Amber (warning)
  amber: {
    50:  '#fffbeb',
    100: '#fef3c7',
    500: '#f59e0b',
    600: '#d97706',
    700: '#b45309',
  },

  // Red (danger)
  red: {
    50:  '#fef2f2',
    100: '#fee2e2',
    500: '#ef4444',
    600: '#dc2626',
    700: '#b91c1c',
  },

  // Sky (info)
  sky: {
    50:  '#f0f9ff',
    100: '#e0f2fe',
    500: '#0ea5e9',
    600: '#0284c7',
    700: '#0369a1',
  },

  // Base
  white: '#ffffff',
  black: '#000000',
} as const;

// ---------------------------------------------------------------------------
// 2. Semantic Token Interfaces
// ---------------------------------------------------------------------------

export interface ColorTokens {
  // Backgrounds
  bg:           string;
  bgSubtle:     string;

  // Surfaces
  surface:      string;
  surfaceRaised:string;
  surfaceMuted: string;

  // Card
  card:         string;
  cardHover:    string;

  // Text
  textPrimary:  string;
  textSecondary:string;
  textMuted:    string;
  textInverse:  string;

  // Border
  border:       string;
  borderStrong: string;

  // Brand / Primary
  primary:        string;
  primaryHover:   string;
  primaryForeground: string;
  primarySubtle:  string;
  primaryMuted:   string;

  // Status — Success
  success:        string;
  successFg:      string;
  successSubtle:  string;
  successBorder:  string;

  // Status — Warning
  warning:        string;
  warningFg:      string;
  warningSubtle:  string;
  warningBorder:  string;

  // Status — Danger
  danger:         string;
  dangerFg:       string;
  dangerSubtle:   string;
  dangerBorder:   string;

  // Status — Info
  info:           string;
  infoFg:         string;
  infoSubtle:     string;
  infoBorder:     string;
}

// ---------------------------------------------------------------------------
// 3. Light Theme Color Tokens
// ---------------------------------------------------------------------------

export const lightColors: ColorTokens = {
  bg:            '#F6F6F8',
  bgSubtle:      palette.slate[100],

  surface:       palette.white,
  surfaceRaised: palette.white,
  surfaceMuted:  palette.slate[50],

  card:          palette.white,
  cardHover:     palette.slate[50],

  textPrimary:   palette.slate[900],
  textSecondary: palette.slate[600],
  textMuted:     palette.slate[500],
  textInverse:   palette.white,

  border:        palette.slate[200],
  borderStrong:  palette.slate[300],

  primary:           palette.indigo[700],
  primaryHover:      palette.indigo[800],
  primaryForeground: palette.white,
  primarySubtle:     palette.indigo[50],
  primaryMuted:      palette.indigo[100],

  success:       palette.green[600],
  successFg:     palette.green[700],
  successSubtle: palette.green[50],
  successBorder: palette.green[100],

  warning:       palette.amber[600],
  warningFg:     palette.amber[700],
  warningSubtle: palette.amber[50],
  warningBorder: palette.amber[100],

  danger:        palette.red[600],
  dangerFg:      palette.red[700],
  dangerSubtle:  palette.red[50],
  dangerBorder:  palette.red[100],

  info:          palette.sky[600],
  infoFg:        palette.sky[700],
  infoSubtle:    palette.sky[50],
  infoBorder:    palette.sky[100],
};

// ---------------------------------------------------------------------------
// 4. Dark Theme Color Tokens
// ---------------------------------------------------------------------------

export const darkColors: ColorTokens = {
  bg:            '#14131F',
  bgSubtle:      '#1a1928',

  surface:       palette.slate[900],
  surfaceRaised: palette.slate[800],
  surfaceMuted:  palette.slate[800],

  card:          palette.slate[900],
  cardHover:     palette.slate[800],

  textPrimary:   palette.slate[100],
  textSecondary: palette.slate[400],
  textMuted:     palette.slate[500],
  textInverse:   palette.slate[900],

  border:        palette.slate[800],
  borderStrong:  palette.slate[700],

  primary:           palette.indigo[400],
  primaryHover:      palette.indigo[300],
  primaryForeground: palette.white,
  primarySubtle:     'rgba(56, 48, 161, 0.15)',
  primaryMuted:      'rgba(56, 48, 161, 0.25)',

  success:       palette.green[500],
  successFg:     palette.green[100],
  successSubtle: 'rgba(34, 197, 94, 0.12)',
  successBorder: 'rgba(34, 197, 94, 0.25)',

  warning:       palette.amber[500],
  warningFg:     palette.amber[100],
  warningSubtle: 'rgba(245, 158, 11, 0.12)',
  warningBorder: 'rgba(245, 158, 11, 0.25)',

  danger:        palette.red[500],
  dangerFg:      palette.red[100],
  dangerSubtle:  'rgba(239, 68, 68, 0.12)',
  dangerBorder:  'rgba(239, 68, 68, 0.25)',

  info:          palette.sky[500],
  infoFg:        palette.sky[100],
  infoSubtle:    'rgba(14, 165, 233, 0.12)',
  infoBorder:    'rgba(14, 165, 233, 0.25)',
};
