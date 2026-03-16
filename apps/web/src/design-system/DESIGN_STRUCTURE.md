# IWMS Design System — Developer Guide

> **Stack**: React 19 · TypeScript · Vite · Tailwind CSS v3  
> **Rule #1**: Never hardcode a color, spacing, radius, or shadow value in a component. Always use a token.

---

## Folder Structure

```
src/design-system/
├── tokens/
│   ├── colors.ts       — Raw palette + ColorTokens interface (documentation)
│   ├── typography.ts   — Type scale definitions (programmatic use)
│   ├── spacing.ts      — Spacing scale + semantic aliases
│   ├── radius.ts       — Border radius tokens
│   ├── shadows.ts      — Shadow tokens
│   └── borders.ts      — Border shorthand helpers
├── theme/
│   ├── types.ts        — ThemeMode, Theme, ThemeContextType interfaces
│   ├── light.ts        — Light theme object { mode: 'light' }
│   ├── dark.ts         — Dark theme object { mode: 'dark' }
│   ├── context.ts      — ThemeContext + useTheme() hook
│   └── provider.tsx    — ThemeProvider component
├── styles/
│   ├── theme.css       — CSS custom properties for [data-theme="light|dark"]
│   └── globals.css     — CSS reset, Inter font import, base html/body styles
└── index.ts            — Barrel export (single import entry point)
```

---

## How the Theme System Works

```
ThemeProvider mounts
    ↓
Reads localStorage → falls back to OS prefers-color-scheme
    ↓
Sets document.documentElement.setAttribute('data-theme', 'light' | 'dark')
    ↓
CSS [data-theme="dark"] block in theme.css activates
    ↓
All --color-* CSS custom properties update → every component re-paints instantly
```

**The CSS file is the single source of truth for color values.**  
TypeScript token files (`lightColors`, `darkColors` in `colors.ts`) serve as documentation and reference — they are not injected at runtime.

---

## How to Consume Tokens

### Option A — Tailwind classes (preferred for component styling)

```tsx
<div className="bg-card rounded-card shadow-card border border-border p-card-padding">
  <h3 className="text-h3 text-text-primary">Card Title</h3>
  <p className="text-body text-text-secondary">Description</p>
  <span className="bg-success-subtle text-success text-micro rounded-badge px-2 py-1">
    ACTIVE
  </span>
</div>
```

### Option B — CSS custom properties (for inline styles or raw CSS)

```tsx
<div style={{
  background:   'var(--color-card)',
  borderRadius: 'var(--radius-xl)',
  boxShadow:    'var(--shadow-card)',
  padding:      'var(--color-border)',  // ← use spacing tokens from Tailwind instead
}}/>
```

### Option C — `useTheme()` hook (for conditional logic only)

```tsx
import { useTheme } from '@/design-system';

function MyComponent() {
  const { themeMode, toggleTheme } = useTheme();
  return <button onClick={toggleTheme}>{themeMode === 'dark' ? '☀️' : '🌙'}</button>;
}
```

### Import path

```ts
// Always import from the barrel — never from individual token files
import { useTheme, ThemeProvider, typographyScale } from '@/design-system';

// ❌ Never do this
import { useTheme } from '@/design-system/theme/context';
```

---

## Available Tailwind Semantic Classes

### Colors
| Class | Token | Usage |
|---|---|---|
| `bg-bg` | `--color-bg` | Page background |
| `bg-surface` | `--color-surface` | Content area / panel |
| `bg-card` | `--color-card` | Card background |
| `bg-primary` | `--color-primary` | Brand color fill |
| `bg-primary-subtle` | `--color-primary-subtle` | Light brand tint |
| `bg-success-subtle` | `--color-success-subtle` | Success status background |
| `bg-warning-subtle` | `--color-warning-subtle` | Warning status background |
| `bg-danger-subtle` | `--color-danger-subtle` | Danger status background |
| `bg-info-subtle` | `--color-info-subtle` | Info status background |
| `text-text-primary` | `--color-text-primary` | Main body text |
| `text-text-secondary` | `--color-text-secondary` | Supporting text |
| `text-text-muted` | `--color-text-muted` | Captions, timestamps |
| `border-border` | `--color-border` | Element borders |

### Typography
| Class | Size | Weight | Use for |
|---|---|---|---|
| `text-display` | 2.25rem | 700 | Hero numbers, KPI values |
| `text-h1` | 1.875rem | 700 | Page titles |
| `text-h2` | 1.5rem | 600 | Section headings |
| `text-h3` | 1.125rem | 600 | Card / widget titles |
| `text-h4` | 1rem | 600 | Sub-section titles |
| `text-body` | 0.875rem | 400 | Standard body text |
| `text-body-sm` | 0.8125rem | 400 | Secondary descriptions |
| `text-label` | 0.875rem | 500 | Form labels, table headers |
| `text-caption` | 0.75rem | 400 | Timestamps, metadata |
| `text-button` | 0.875rem | 500 | Button labels |
| `text-micro` | 0.6875rem | 600 | Uppercase badges, tags |

### Spacing (semantic aliases)
| Class | Value | Use for |
|---|---|---|
| `p-card-padding` | 24px | Card inner padding |
| `gap-card-gap` | 16px | Gap between card sections |
| `px-page-padding-x` | 32px | Page horizontal padding |
| `py-page-padding-y` | 24px | Page vertical padding |
| `gap-section-gap` | 32px | Gap between page sections |
| `gap-content-gap` | 24px | Gap between content items |
| `gap-form-field-gap` | 20px | Gap between form fields |
| `mt-form-label-gap` | 6px | Label → input gap |
| `px-control-padding-x` | 16px | Button/input horizontal padding |
| `py-control-padding-y` | 8px | Button/input vertical padding |

### Radius
| Class | Value | Use for |
|---|---|---|
| `rounded-control` | 8px | Buttons, inputs, dropdowns |
| `rounded-card` | 12px | Cards, modals, panels |
| `rounded-badge` | 9999px | Status badges, pills, avatars |
| `rounded-sm` | 4px | Tiny elements |
| `rounded-lg` | 8px | (same as control) |
| `rounded-xl` | 12px | (same as card) |

### Shadows
| Class | Use for |
|---|---|
| `shadow-card` | Default card elevation |
| `shadow-sm` | Subtle hover lifts |
| `shadow-md` | Elevated cards, dropdowns |
| `shadow-lg` | Modals, dialogs |
| `shadow-focus` | Focus rings on interactive elements |

---

## Adding New Tokens

### Adding a new color
1. Add the semantic name to `ColorTokens` interface in `tokens/colors.ts`
2. Add the light value to the `[data-theme="light"]` block in `styles/theme.css`
3. Add the dark value to the `[data-theme="dark"]` block in `styles/theme.css`
4. Add the Tailwind mapping to `tailwind.config.js` under `colors`
5. Update `lightColors` / `darkColors` in `tokens/colors.ts` (documentation reference)

### Adding a new spacing alias
1. Add to `semanticSpacing` in `tokens/spacing.ts`
2. Add the matching entry to `tailwind.config.js` under `spacing`

### Adding a new component variant
Use existing tokens only — no new hardcoded values. If a value doesn't have a token, create one first.

---

## Wiring ThemeProvider

`ThemeProvider` must wrap the entire app at the root level:

```tsx
// App.tsx
import { ThemeProvider } from './design-system';

function App() {
  return (
    <ThemeProvider>
      <YourApp />
    </ThemeProvider>
  );
}
```

`ThemeProvider` accepts an optional `defaultTheme` prop for testing:

```tsx
<ThemeProvider defaultTheme="dark">
  <YourApp />
</ThemeProvider>
```

---

## Rules for Contributors

| ✅ Do | ❌ Don't |
|---|---|
| Use `var(--color-*)` CSS vars | Hardcode hex values in components |
| Use Tailwind semantic classes | Use arbitrary Tailwind values like `bg-[#3830A1]` |
| Import from `@/design-system` barrel | Import from individual token files |
| Add new values via `theme.css` first | Add colors directly to component styles |
| Use `useTheme()` only for mode logic | Use `useTheme()` to access color values |
| Keep `tailwind.config.js` and `typography.ts` in sync | Let the two type scales diverge |
