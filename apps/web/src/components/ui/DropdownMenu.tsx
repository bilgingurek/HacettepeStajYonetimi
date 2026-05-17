import type { ReactNode } from 'react';

// ─── Types ────────────────────────────────────────────────────────────────────

export interface DropdownItem {
    id: string;
    icon?: ReactNode;
    label: string;
    onClick?: () => void;
    /** Render as non-interactive info row */
    infoOnly?: boolean;
    /** Apply danger/destructive styling */
    danger?: boolean;
    disabled?: boolean;
    hidden?: boolean;
}

interface DropdownMenuProps {
    items: DropdownItem[];
    /** Optional header slot rendered above the first divider */
    header?: ReactNode;
    className?: string;
}

// ─── DropdownMenuItem ─────────────────────────────────────────────────────────

function DropdownMenuItem({ item }: { item: DropdownItem }) {
    if (item.hidden) return null;

    const baseClass = [
        'flex w-full items-center gap-3 rounded-control px-3 py-2 text-left text-body-sm transition-colors',
        item.disabled
            ? 'cursor-not-allowed opacity-40'
            : item.infoOnly
                ? 'cursor-default'
                : 'cursor-pointer',
        item.danger
            ? 'text-danger hover:bg-danger-subtle'
            : item.infoOnly
                ? 'text-text-muted'
                : 'text-text-secondary hover:bg-surface hover:text-text-primary',
    ].join(' ');

    if (item.infoOnly || item.disabled) {
        return (
            <div className={baseClass} aria-disabled={item.disabled}>
                {item.icon && <span className="shrink-0">{item.icon}</span>}
                <span className="truncate">{item.label}</span>
            </div>
        );
    }

    return (
        <button
            type="button"
            onClick={item.onClick}
            className={baseClass}
            disabled={item.disabled}
        >
            {item.icon && <span className="shrink-0">{item.icon}</span>}
            <span className="truncate">{item.label}</span>
        </button>
    );
}

// ─── DropdownDivider ──────────────────────────────────────────────────────────

export function DropdownDivider() {
    return <div className="my-1 h-px bg-border" />;
}

// ─── DropdownMenu ─────────────────────────────────────────────────────────────

/**
 * Reusable dropdown panel. Caller is responsible for positioning (absolute/relative container).
 * Pass `items` as a flat list; use `item.infoOnly` for non-clickable display rows.
 * Insert `<DropdownDivider />` between item groups by splitting items into sections.
 */
export function DropdownMenu({ items, header, className }: DropdownMenuProps) {
    return (
        <div
            className={[
                'rounded-card border border-border bg-card p-2 shadow-card',
                className ?? '',
            ].join(' ')}
            role="menu"
        >
            {header && (
                <>
                    {header}
                    <DropdownDivider />
                </>
            )}
            {items.filter((i) => !i.hidden).map((item) => (
                <DropdownMenuItem key={item.id} item={item} />
            ))}
        </div>
    );
}
