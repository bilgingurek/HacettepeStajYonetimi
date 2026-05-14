export interface CompanyAvatarProps {
  initials: string;
  color: string;
}

export function CompanyAvatar({ initials, color }: CompanyAvatarProps) {
  return (
    <div
      className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full text-xs font-semibold text-white"
      style={{ background: color }}
    >
      {initials}
    </div>
  );
}
