import { useEffect, useRef, useState } from "react";
import {
  Bell,
  ChevronDown,
  LogOut,
  Mail,
  Moon,
  Search,
  Sun,
  User,
} from "lucide-react";
import { useTranslation } from "react-i18next";
import { useTheme } from "../../design-system";
import { LanguageSwitcher } from "../LanguageSwitcher";

type MockUser = {
  fullName: string;
  roleLabel: string;
  email: string;
  initials: string;
};

interface TopbarProps {
  useMockUser?: boolean;
  showLogoInsteadOfSearch?: boolean;
  hacettepeLogoSrc?: string;
  user?: MockUser | null;
  onLogout?: () => void;
}

const mockStudentUser: MockUser = {
  fullName: "Alex Johnson",
  roleLabel: "COMPUTER SCIENCE STUDENT",
  email: "alex.johnson@hacettepe.edu.tr",
  initials: "A",
};

const Avatar = ({
  initials,
  size = "sm",
}: {
  initials: string;
  size?: "sm" | "md";
}) => {
  const sizeClass = size === "sm" ? "h-8 w-8 text-micro" : "h-10 w-10 text-button";

  return (
    <div
      className={`flex ${sizeClass} items-center justify-center rounded-badge bg-primary text-white`}
    >
      {initials}
    </div>
  );
};

export const Topbar = ({
  useMockUser = true,
  showLogoInsteadOfSearch = false,
  hacettepeLogoSrc = "/hacettepe-logo.png",
  user = null,
  onLogout,
}: TopbarProps) => {
  const { t } = useTranslation("common");
  const { themeMode, toggleTheme } = useTheme();
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement | null>(null);

  const currentUser = useMockUser ? mockStudentUser : user;

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (!dropdownRef.current) return;

      if (!dropdownRef.current.contains(event.target as Node)) {
        setIsDropdownOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  return (
    <header className="flex items-center justify-between border-b border-border bg-card px-6 py-3">
      {/* Left */}
      <div className="flex items-center">
        {showLogoInsteadOfSearch ? (
          <div className="flex items-center gap-3">
            <div className="flex h-10 items-center justify-center rounded-control bg-surface px-3">
              <img
                src={hacettepeLogoSrc}
                alt="Hacettepe University Logo"
                className="h-7 w-auto object-contain"
                onError={(e) => {
                  e.currentTarget.style.display = "none";
                }}
              />
              <span className="text-body-sm text-text-primary">
                Hacettepe University
              </span>
            </div>
          </div>
        ) : (
          <div className="hidden w-[240px] items-center gap-2 rounded-control bg-surface px-3 py-2 md:flex">
            <Search size={14} className="text-text-muted" />
            <input
              type="text"
              placeholder={t("search")}
              className="w-full bg-transparent text-caption text-text-primary outline-none placeholder:text-text-muted"
            />
          </div>
        )}

        {/* Mobile fallback */}
        <div className="md:hidden">
          <span className="text-h4 text-text-primary">IWMS</span>
        </div>
      </div>

      {/* Right */}
      <div className="flex items-center gap-3 md:gap-5">
        {/* Language switcher */}
        <LanguageSwitcher />

        {/* Notification */}
        <button
          type="button"
          aria-label={t("notifications")}
          className="flex h-8 w-8 items-center justify-center text-text-muted transition-colors hover:text-text-primary"
        >
          <Bell size={16} />
        </button>

        {/* Profile summary + dropdown */}
        <div className="relative" ref={dropdownRef}>
          <button
            type="button"
            onClick={() => setIsDropdownOpen((prev) => !prev)}
            className="flex items-center gap-2 rounded-control px-2 py-1.5 transition-colors hover:bg-surface"
          >
            <div className="hidden text-right leading-tight sm:block">
              <p className="text-caption text-text-primary">
                {currentUser?.fullName ?? "Unknown User"}
              </p>
              <p className="text-micro text-text-muted">
                {currentUser?.roleLabel ?? "USER"}
              </p>
            </div>

            <Avatar initials={currentUser?.initials ?? "U"} size="sm" />
            <ChevronDown size={14} className="hidden text-text-muted sm:block" />
          </button>

          {isDropdownOpen && (
            <div className="absolute right-0 top-12 z-50 w-64 rounded-card border border-border bg-card p-2 shadow-card">
              {/* Kullanıcı özeti */}
              <div className="flex items-center gap-3 rounded-control px-3 py-2">
                <Avatar initials={currentUser?.initials ?? "U"} size="md" />
                <div className="min-w-0">
                  <p className="text-body-sm text-text-primary">
                    {currentUser?.fullName ?? "Unknown User"}
                  </p>
                  <p className="truncate text-caption text-text-muted">
                    {currentUser?.email ?? "no-email@example.com"}
                  </p>
                </div>
              </div>

              <div className="my-2 h-px bg-border" />

              {/* Profil Bilgileri */}
              <button
                type="button"
                className="flex w-full items-center gap-3 rounded-control px-3 py-2 text-left text-body-sm text-text-secondary transition-colors hover:bg-surface hover:text-text-primary"
              >
                <User size={16} />
                <span>{t("profile")}</span>
              </button>

              {/* Mail */}
              <div className="flex w-full items-center gap-3 rounded-control px-3 py-2 text-body-sm text-text-secondary">
                <Mail size={16} />
                <span className="truncate">
                  {currentUser?.email ?? "no-email@example.com"}
                </span>
              </div>

              {/* Theme toggle */}
              <button
                type="button"
                onClick={toggleTheme}
                className="flex w-full items-center gap-3 rounded-control px-3 py-2 text-left text-body-sm text-text-secondary transition-colors hover:bg-surface hover:text-text-primary"
              >
                {themeMode === "light" ? <Moon size={16} /> : <Sun size={16} />}
                <span>
                  {themeMode === "light" ? t("darkMode") : t("lightMode")}
                </span>
              </button>

              {/* Log out */}
              <button
                type="button"
                onClick={onLogout}
                className="flex w-full items-center gap-3 rounded-control px-3 py-2 text-left text-body-sm text-text-secondary transition-colors hover:bg-surface hover:text-text-primary"
              >
                <LogOut size={16} />
                <span>{t("logout")}</span>
              </button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
};