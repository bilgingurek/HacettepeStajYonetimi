import { forwardRef } from 'react';
import type { InputHTMLAttributes, ReactNode } from 'react';

interface InputFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  rightAddon?: ReactNode;
  labelRight?: ReactNode;
}

export const InputField = forwardRef<HTMLInputElement, InputFieldProps>(
  ({ label, error, rightAddon, labelRight, className, ...rest }, ref) => {
    return (
      <div className="flex flex-col gap-form-label-gap">
        {(label || labelRight) && (
          <div className="flex justify-between items-center">
            {label && (
              <label className="text-label text-text-primary font-sans">
                {label}
              </label>
            )}
            {labelRight}
          </div>
        )}

        <div className="relative flex items-center">
          <input
            ref={ref}
            className={[
              'h-11 rounded-control border bg-surface text-text-primary text-sm font-sans w-full',
              'focus:outline-none focus:shadow-focus transition-colors duration-150',
              rightAddon ? 'pr-11 pl-[14px]' : 'px-[14px]',
              error
                ? 'border-danger focus:border-danger'
                : 'border-border focus:border-primary',
              className ?? '',
            ].filter(Boolean).join(' ')}
            {...rest}
          />
          {rightAddon && (
            <div className="absolute right-3 flex items-center">
              {rightAddon}
            </div>
          )}
        </div>

        {error && (
          <span className="text-body-sm text-danger font-sans">
            {error}
          </span>
        )}
      </div>
    );
  }
);

InputField.displayName = 'InputField';
