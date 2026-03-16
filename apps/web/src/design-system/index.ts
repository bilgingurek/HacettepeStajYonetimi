/**
 * IWMS Design System — Barrel Export
 *
 * Single entry point for the entire design system.
 * Import from here in application code; never import from individual token files directly.
 *
 * @example
 * import { useTheme, ThemeProvider, typographyScale } from '@/design-system';
 */

// Tokens
export * from './tokens/colors';
export * from './tokens/typography';
export * from './tokens/spacing';
export * from './tokens/radius';
export * from './tokens/shadows';
export * from './tokens/borders';

// Theme
export * from './theme/types';
export * from './theme/light';
export * from './theme/dark';
export { ThemeContext, useTheme } from './theme/context';
export { ThemeProvider } from './theme/provider';
