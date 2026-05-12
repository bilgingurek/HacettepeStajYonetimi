import { useEffect, useMemo, useRef, useState } from "react";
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
import { useLocation, useNavigate } from "react-router-dom";
import { useTheme } from "../../design-system";
import { listMyNotifications } from "../../services/notifications";
import type { StudentNotification } from "../../types/notification";
import type { SidebarRole } from "../sidebar/sidebar.config";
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
  authToken?: string | null;
  currentRole?: SidebarRole;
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
  authToken = null,
  currentRole,
  onLogout,
}: TopbarProps) => {
  const { t } = useTranslation("common");
  const navigate = useNavigate();
  const location = useLocation();
  const { themeMode, toggleTheme } = useTheme();
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);
  const [isNotificationsOpen, setIsNotificationsOpen] = useState(false);
  const [notifications, setNotifications] = useState<StudentNotification[]>([]);
  const dropdownRef = useRef<HTMLDivElement | null>(null);
  const notificationsRef = useRef<HTMLDivElement | null>(null);
  const notificationsCloseTimeoutRef = useRef<number | null>(null);

  const currentUser = useMockUser ? mockStudentUser : user;
  const isStudentView = currentRole === "STUDENT";
  const unreadCount = useMemo(
    () => notifications.filter((notification) => !notification.read).length,
    [notifications],
  );

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      const target = event.target as Node;
      const clickedProfile = dropdownRef.current?.contains(target) ?? false;
      const clickedNotifications = notificationsRef.current?.contains(target) ?? false;

      if (!clickedProfile) {
        setIsDropdownOpen(false);
      }

      if (!clickedNotifications) {
        setIsNotificationsOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  useEffect(() => {
    return () => {
      if (notificationsCloseTimeoutRef.current) {
        window.clearTimeout(notificationsCloseTimeoutRef.current);
      }
    };
  }, []);

  useEffect(() => {
    if (!isStudentView || !authToken) {
      return;
    }

    let isCancelled = false;
    const loadNotifications = () => {
      listMyNotifications(authToken)
        .then((data) => {
          if (isCancelled) {
            return;
          }

          setNotifications(data);
        })
        .catch(() => {
          if (isCancelled) {
            return;
          }

          setNotifications([]);
        });
    };

    const handleNotificationsUpdated = () => {
      loadNotifications();
    };

    loadNotifications();
    window.addEventListener("iwms-notifications-updated", handleNotificationsUpdated);

    return () => {
      isCancelled = true;
      window.removeEventListener("iwms-notifications-updated", handleNotificationsUpdated);
    };
  }, [authToken, isStudentView, location.pathname]);

  const hasNotifications = notifications.length > 0;
  const notificationDotClass =
    unreadCount > 0 ? "bg-danger" : "bg-primary";

  const formatNotificationDate = (value: string) => {
    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {
      return "";
    }

    return new Intl.DateTimeFormat("tr-TR", {
      dateStyle: "short",
      timeStyle: "short",
    }).format(date);
  };

  const clearNotificationsCloseTimer = () => {
    if (notificationsCloseTimeoutRef.current) {
      window.clearTimeout(notificationsCloseTimeoutRef.current);
      notificationsCloseTimeoutRef.current = null;
    }
  };

  const openNotificationsPanel = () => {
    clearNotificationsCloseTimer();
    setIsNotificationsOpen(true);
  };

  const scheduleNotificationsClose = () => {
    clearNotificationsCloseTimer();
    notificationsCloseTimeoutRef.current = window.setTimeout(() => {
      setIsNotificationsOpen(false);
    }, 120);
  };

  const handleNotificationClick = (notificationId: number) => {
    setIsNotificationsOpen(false);
    navigate("/student/notifications", {
      state: {
        selectedNotificationId: notificationId,
        markAsReadOnOpen: true,
      },
    });
  };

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
        {isStudentView && (
          <div
            className="relative"
            ref={notificationsRef}
            onMouseEnter={openNotificationsPanel}
            onMouseLeave={scheduleNotificationsClose}
          >
            <button
              type="button"
              aria-label={t("notifications")}
              onClick={() => navigate("/student/notifications")}
              className="relative flex h-8 w-8 items-center justify-center text-text-muted transition-colors hover:text-text-primary"
            >
              <Bell size={16} />
              {hasNotifications && (
                <span
                  className={`absolute right-0 top-0 inline-flex h-2.5 w-2.5 rounded-full ${notificationDotClass}`}
                />
              )}
            </button>

            {isNotificationsOpen && (
              <div className="absolute right-0 top-11 z-50 w-[360px] rounded-card border border-border bg-card p-2 shadow-card">
                <div className="flex items-center justify-between px-3 py-2">
                  <div>
                    <p className="text-body-sm text-text-primary">{t("notifications")}</p>
                    <p className="text-caption text-text-muted">
                      {t("notificationsUnreadCount", { count: unreadCount })}
                    </p>
                  </div>
                </div>

                <div className="my-1 h-px bg-border" />

                <div className="max-h-80 overflow-y-auto pr-1">
                  {!hasNotifications ? (
                    <div className="rounded-control px-3 py-6 text-center text-body-sm text-text-secondary">
                      {t("notificationsEmpty")}
                    </div>
                  ) : (
                    <div className="flex flex-col gap-2">
                      {notifications.map((notification) => (
                        <button
                          key={notification.id}
                          type="button"
                          onClick={() => handleNotificationClick(notification.id)}
                          className="rounded-control border border-border bg-surface px-3 py-3 text-left transition-colors hover:bg-card-hover"
                        >
                          <div className="flex items-start gap-3">
                            <span
                              className={`mt-1 inline-flex h-2.5 w-2.5 rounded-full ${
                                notification.read ? "bg-primary" : "bg-danger"
                              }`}
                            />
                            <div className="min-w-0 flex-1">
                              <div className="flex items-center justify-between gap-2">
                                <p className="truncate text-body-sm text-text-primary">
                                  {notification.title}
                                </p>
                                <span className="shrink-0 text-micro text-text-muted">
                                  {formatNotificationDate(notification.createdAt)}
                                </span>
                              </div>
                              <p className="mt-1 line-clamp-2 text-body-sm text-text-secondary">
                                {notification.message}
                              </p>
                            </div>
                          </div>
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            )}
          </div>
        )}
        {/* Language switcher */}
        <LanguageSwitcher />

        {/* Profile summary + dropdown */}
        <div className="relative" ref={dropdownRef}>
          <button
            type="button"
            onClick={() => {
              setIsDropdownOpen((prev) => !prev);
            }}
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
                id="topbar-profile-btn"
                onClick={() => {
                  setIsDropdownOpen(false);
                  navigate('/profile');
                }}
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
