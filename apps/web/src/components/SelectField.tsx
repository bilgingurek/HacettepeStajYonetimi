import { forwardRef } from 'react';
import type { SelectHTMLAttributes, ReactNode } from 'react';
import { ChevronDown } from 'lucide-react';

interface SelectFieldProps extends SelectHTMLAttributes<HTMLSelectElement> {
    label?: string;
    error?: string;
    children: ReactNode;
}

export const SelectField = forwardRef<HTMLSelectElement, SelectFieldProps>(
    ({ label, error, children, className, ...rest }, ref) => {
        return (
            <div className="flex flex-col gap-form-label-gap">
                {label && (
                    <label className="text-label text-text-primary font-sans">{label}</label>
                )}

                <div className="relative flex items-center">
                    <select
                        ref={ref}
                        className={[
                            'h-11 w-full appearance-none rounded-control border bg-surface',
                            'pl-[14px] pr-10 text-sm font-sans text-text-primary',
                            'focus:outline-none focus:shadow-focus transition-colors duration-150 cursor-pointer',
                            'disabled:opacity-60 disabled:cursor-not-allowed',
                            error
                                ? 'border-danger focus:border-danger'
                                : 'border-border focus:border-primary',
                            className ?? '',
                        ]
                            .filter(Boolean)
                            .join(' ')}
                        {...rest}
                    >
                        {children}
                    </select>

                    {/* Custom chevron — replaces the native browser arrow */}
                    <div className="pointer-events-none absolute right-3 flex items-center">
                        <ChevronDown size={16} strokeWidth={2} className="text-text-muted" />
                    </div>
                </div>

                {error && (
                    <span className="text-body-sm text-danger font-sans">{error}</span>
                )}
            </div>
        );
    }
);

SelectField.displayName = 'SelectField';
