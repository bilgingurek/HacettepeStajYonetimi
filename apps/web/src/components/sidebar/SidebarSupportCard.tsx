// apps/web/src/components/sidebar/SidebarSupportCard.tsx

export const SidebarSupportCard = () => {
  return (
    <div className="rounded-card border border-border bg-card p-4 shadow-card">
      <p className="text-micro → text-[10px] tracking-wide">SUPPORT</p>

      <p className="mt-2 text-body-sm text-text-secondary">
        Need help with your internship process?
      </p>

      <button
        type="button"
        onClick={() => {
          window.location.href = 'mailto:advisor@hacettepe.edu.tr';
        }}
        className="mt-4 w-full rounded-control bg-primary px-control-padding-x py-control-padding-y text-button text-white transition-opacity hover:opacity-90"
      >
        Contact Advisor
      </button>
    </div>
  );
};