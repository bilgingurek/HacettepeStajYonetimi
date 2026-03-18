import { forwardRef } from 'react';
import type { InputHTMLAttributes, ReactNode } from 'react';

interface InputFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  rightAddon?: ReactNode;
  labelRight?: ReactNode;
}

export const InputField = forwardRef<HTMLInputElement, InputFieldProps>(
  ({ label, error, rightAddon, labelRight, style, ...rest }, ref) => {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
        {(label || labelRight) && (
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            {label && (
              <label
                style={{
                  fontSize: '0.875rem',
                  fontWeight: 500,
                  color: 'var(--color-text-primary)',
                  fontFamily: 'var(--font-sans)',
                }}
              >
                {label}
              </label>
            )}
            {labelRight}
          </div>
        )}

        <div style={{ position: 'relative', display: 'flex', alignItems: 'center' }}>
          <input
            ref={ref}
            style={{
              height: '44px',
              padding: rightAddon ? '0 44px 0 14px' : '0 14px',
              borderRadius: 'var(--radius-lg)',
              border: `1px solid ${error ? '#ef4444' : 'var(--color-border)'}`,
              background: 'var(--color-surface)',
              color: 'var(--color-text-primary)',
              fontSize: '0.9375rem',
              fontFamily: 'var(--font-sans)',
              outline: 'none',
              width: '100%',
              boxSizing: 'border-box',
              transition: 'border-color 0.15s ease',
              ...style,
            }}
            onFocus={(e) => {
              e.target.style.borderColor = error ? '#ef4444' : 'var(--color-primary)';
              rest.onFocus?.(e);
            }}
            onBlur={(e) => {
              e.target.style.borderColor = error ? '#ef4444' : 'var(--color-border)';
              rest.onBlur?.(e);
            }}
            {...rest}
          />
          {rightAddon && (
            <div
              style={{
                position: 'absolute',
                right: '12px',
                display: 'flex',
                alignItems: 'center',
              }}
            >
              {rightAddon}
            </div>
          )}
        </div>

        {error && (
          <span
            style={{
              fontSize: '0.8125rem',
              color: '#ef4444',
              fontFamily: 'var(--font-sans)',
            }}
          >
            {error}
          </span>
        )}
      </div>
    );
  }
);

InputField.displayName = 'InputField';
