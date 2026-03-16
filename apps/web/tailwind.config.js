/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}"
  ],
  darkMode: ['attribute', '[data-theme="dark"]'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'sans-serif'],
        mono: ['JetBrains Mono', 'Fira Code', 'monospace'],
      },

      colors: {
        // Backgrounds
        bg: 'var(--color-bg)',
        'bg-subtle': 'var(--color-bg-subtle)',

        // Surfaces
        surface: 'var(--color-surface)',
        'surface-raised': 'var(--color-surface-raised)',
        'surface-muted': 'var(--color-surface-muted)',

        // Card
        card: 'var(--color-card)',
        'card-hover': 'var(--color-card-hover)',

        // Text
        'text-primary': 'var(--color-text-primary)',
        'text-secondary': 'var(--color-text-secondary)',
        'text-muted': 'var(--color-text-muted)',
        'text-inverse': 'var(--color-text-inverse)',

        // Border
        border: 'var(--color-border)',
        'border-strong': 'var(--color-border-strong)',

        // Brand
        primary: {
          DEFAULT: 'var(--color-primary)',
          hover: 'var(--color-primary-hover)',
          fg: 'var(--color-primary-foreground)',
          subtle: 'var(--color-primary-subtle)',
          muted: 'var(--color-primary-muted)',
        },

        // Status
        success: {
          DEFAULT: 'var(--color-success)',
          fg: 'var(--color-success-fg)',
          subtle: 'var(--color-success-subtle)',
          border: 'var(--color-success-border)',
        },
        warning: {
          DEFAULT: 'var(--color-warning)',
          fg: 'var(--color-warning-fg)',
          subtle: 'var(--color-warning-subtle)',
          border: 'var(--color-warning-border)',
        },
        danger: {
          DEFAULT: 'var(--color-danger)',
          fg: 'var(--color-danger-fg)',
          subtle: 'var(--color-danger-subtle)',
          border: 'var(--color-danger-border)',
        },
        info: {
          DEFAULT: 'var(--color-info)',
          fg: 'var(--color-info-fg)',
          subtle: 'var(--color-info-subtle)',
          border: 'var(--color-info-border)',
        },
      },

      borderRadius: {
        none: 'var(--radius-none)',
        sm: 'var(--radius-sm)',
        md: 'var(--radius-md)',
        DEFAULT: 'var(--radius-md)',
        lg: 'var(--radius-lg)',
        xl: 'var(--radius-xl)',
        '2xl': 'var(--radius-2xl)',
        '3xl': 'var(--radius-3xl)',
        full: 'var(--radius-full)',
        // Semantic aliases
        control: 'var(--radius-lg)',
        card: 'var(--radius-xl)',
        badge: 'var(--radius-full)',
      },

      boxShadow: {
        none: 'var(--shadow-none)',
        xs: 'var(--shadow-xs)',
        sm: 'var(--shadow-sm)',
        card: 'var(--shadow-card)',
        DEFAULT: 'var(--shadow-card)',
        md: 'var(--shadow-md)',
        lg: 'var(--shadow-lg)',
        xl: 'var(--shadow-xl)',
        focus: 'var(--shadow-focus)',
        inner: 'var(--shadow-inner)',
      },

      // Typography scale — keep in sync with tokens/typography.ts typographyScale.
      // This is the Tailwind consumer; typography.ts is for programmatic use
      // (components via React style props, Storybook, future React Native, etc.).
      fontSize: {
        'display': ['2.25rem', { lineHeight: '2.75rem', fontWeight: '700', letterSpacing: '-0.025em' }],
        'h1': ['1.875rem', { lineHeight: '2.375rem', fontWeight: '700', letterSpacing: '-0.02em' }],
        'h2': ['1.5rem', { lineHeight: '2rem', fontWeight: '600', letterSpacing: '-0.015em' }],
        'h3': ['1.125rem', { lineHeight: '1.75rem', fontWeight: '600', letterSpacing: '-0.01em' }],
        'h4': ['1rem', { lineHeight: '1.5rem', fontWeight: '600' }],
        'body': ['0.875rem', { lineHeight: '1.5rem', fontWeight: '400' }],
        'body-sm': ['0.8125rem', { lineHeight: '1.375rem', fontWeight: '400' }],
        'label': ['0.875rem', { lineHeight: '1.25rem', fontWeight: '500' }],
        'caption': ['0.75rem', { lineHeight: '1.125rem', fontWeight: '400' }],
        'button': ['0.875rem', { lineHeight: '1.25rem', fontWeight: '500', letterSpacing: '0.005em' }],
        'micro': ['0.6875rem', { lineHeight: '1rem', fontWeight: '600', letterSpacing: '0.06em' }],
        'code': ['0.8125rem', { lineHeight: '1.5rem', fontWeight: '400' }],
      },

      // Spacing — semantic aliases from tokens/spacing.ts semanticSpacing.
      // Use these in components instead of raw numbers.
      // Example: p-card-padding, px-page-padding-x, gap-section-gap
      spacing: {
        // Extra numeric steps not in Tailwind default
        '4.5': '18px',
        '13': '52px',
        '18': '72px',
        '22': '88px',
        // Semantic aliases
        'card-padding': '24px',  // cardPadding
        'card-gap': '16px',  // cardGap
        'page-padding-x': '32px',  // pagePaddingX
        'page-padding-y': '24px',  // pagePaddingY
        'section-gap': '32px',  // sectionGap
        'content-gap': '24px',  // contentGap
        'form-field-gap': '20px',  // formFieldGap
        'form-label-gap': '6px',   // formLabelGap
        'control-padding-x': '16px',  // controlPaddingX
        'control-padding-y': '8px',   // controlPaddingY
        'nav-item-x': '12px',  // navItemPaddingX
        'nav-item-y': '8px',   // navItemPaddingY
        'sidebar': '256px', // sidebarWidth
      },

      transitionDuration: {
        fast: '100ms',
        DEFAULT: '150ms',
        slow: '250ms',
        slower: '350ms',
      },
    },
  },
  plugins: [],
}