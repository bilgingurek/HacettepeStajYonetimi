import type { ButtonHTMLAttributes, ReactNode } from 'react';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  children: ReactNode;
  loading?: boolean;
  variant?: 'primary' | 'secondary' | 'dark' | 'danger';
  fullWidth?: boolean;
}

const variantClasses: Record<string, string> = {
  primary: 'bg-primary text-primary-fg border-0 shadow-sm hover:bg-primary-hover',
  secondary: 'bg-surface text-text-primary border border-border shadow-xs hover:bg-card-hover',
  dark: 'bg-primary text-primary-fg border-0 shadow-sm hover:bg-primary-hover',
  danger: 'bg-danger text-danger-fg border-0 shadow-sm hover:bg-danger-hover',
};

export function Button({
  children,
  loading = false,
  variant = 'primary',
  fullWidth = false,
  disabled,
  className,
  ...rest
}: ButtonProps) {
  return (
    <button
      disabled={disabled || loading}
      className={[
        'h-11 px-5 rounded-control text-sm font-semibold font-sans cursor-pointer',
        'flex items-center justify-center gap-2',
        'transition-opacity duration-150',
        'disabled:opacity-65 disabled:cursor-not-allowed',
        fullWidth ? 'w-full' : '',
        variantClasses[variant],
        className ?? '',
      ].filter(Boolean).join(' ')}
      {...rest}
    >
      {loading ? (
        <>
          <span className="inline-block w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />
          {children}
        </>
      ) : (
        children
      )}
    </button>
  );
}
