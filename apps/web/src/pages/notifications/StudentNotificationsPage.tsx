import { useEffect, useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { useLocation } from "react-router-dom";
import { Trash2 } from "lucide-react";
import {
  listMyNotifications,
  markNotificationAsRead,
  deleteMyNotification,
} from "../../services/notifications";
import { useAuth } from "../../features/auth/useAuth";
import type { StudentNotification } from "../../types/notification";

export function StudentNotificationsPage() {
  const { t, i18n } = useTranslation(["dashboard", "common"]);
  const { token } = useAuth();
  const location = useLocation();
  const [notifications, setNotifications] = useState<StudentNotification[]>([]);
  const [selectedNotificationId, setSelectedNotificationId] = useState<number | null>(null);
  const [state, setState] = useState<"loading" | "success" | "error">("loading");
  const [actionError, setActionError] = useState(false);
  const [filter, setFilter] = useState<"all" | "unread" | "read">("all");
  const routeState = (location.state as {
    selectedNotificationId?: number;
    markAsReadOnOpen?: boolean;
  } | null) ?? null;

  useEffect(() => {
    if (!token) {
      setState("error");
      return;
    }

    let isCancelled = false;
    setState("loading");

    listMyNotifications(token)
      .then((data) => {
        if (isCancelled) {
          return;
        }

        setNotifications(data);
        setSelectedNotificationId((current) =>
          current ??
          routeState?.selectedNotificationId ??
          data[0]?.id ??
          null,
        );
        setState("success");
      })
      .catch(() => {
        if (isCancelled) {
          return;
        }

        setState("error");
      });

    return () => {
      isCancelled = true;
    };
  }, [token, routeState?.selectedNotificationId]);

  const selectedNotification = useMemo(
    () =>
      notifications.find((notification) => notification.id === selectedNotificationId) ??
      notifications[0] ??
      null,
    [notifications, selectedNotificationId],
  );

  const sortedNotifications = useMemo(
    () =>
      [...notifications].sort((left, right) =>
        new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime(),
      ),
    [notifications],
  );

  const filteredNotifications = sortedNotifications.filter((n) =>
    filter === "all" ? true : filter === "read" ? n.read : !n.read,
  );

  const formatDate = (value: string) => {
    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {
      return "";
    }

    return new Intl.DateTimeFormat(
      i18n.language.startsWith("tr") ? "tr-TR" : "en-US",
      {
        dateStyle: "medium",
        timeStyle: "short",
      },
    ).format(date);
  };

  const handleSelectNotification = (notification: StudentNotification) => {
    setSelectedNotificationId(notification.id);
    setActionError(false);

    if (!token || notification.read) {
      return;
    }

    markNotificationAsRead(token, notification.id)
      .then((updated) => {
        setNotifications((prev) =>
          prev.map((item) => (item.id === updated.id ? updated : item)),
        );
        window.dispatchEvent(new Event("iwms-notifications-updated"));
      })
      .catch(() => {
        setActionError(true);
      });
  };

  const handleDeleteNotification = (e: React.MouseEvent, notificationId: number) => {
    e.stopPropagation();

    if (!token) {
      return;
    }

    if (!window.confirm(t("dashboard:notifications.studentPage.deleteConfirm"))) {
      return;
    }

    setNotifications((prev) => prev.filter((item) => item.id !== notificationId));

    if (selectedNotificationId === notificationId) {
      const remaining = notifications.filter((item) => item.id !== notificationId);
      setSelectedNotificationId(remaining[0]?.id ?? null);
    }

    deleteMyNotification(token, notificationId).catch(() => {
      setActionError(true);
    });
  };

  useEffect(() => {
    if (!routeState?.markAsReadOnOpen || !routeState.selectedNotificationId || !token) {
      return;
    }

    const notification = notifications.find(
      (item) => item.id === routeState.selectedNotificationId,
    );

    if (!notification || notification.read) {
      return;
    }

    markNotificationAsRead(token, notification.id)
      .then((updated) => {
        setNotifications((prev) =>
          prev.map((item) => (item.id === updated.id ? updated : item)),
        );
        window.dispatchEvent(new Event("iwms-notifications-updated"));
      })
      .catch(() => {
        setActionError(true);
      });
  }, [
    notifications,
    routeState?.markAsReadOnOpen,
    routeState?.selectedNotificationId,
    token,
  ]);

  const unreadCount = notifications.filter((n) => !n.read).length;
  const readCount = notifications.filter((n) => n.read).length;

  return (
    <div className="flex flex-col gap-section-gap">
      {actionError && (
        <div className="rounded-card border border-danger-border bg-danger-subtle p-card-padding text-body-sm text-danger-fg shadow-card">
          {t("common:notificationsUpdateError")}
        </div>
      )}

      <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
        {/* Header + filter tabs */}
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-h3 text-text-primary">
            {t("common:notifications")}
          </h2>

          <div className="flex items-center gap-1">
            <button
              type="button"
              onClick={() => setFilter("all")}
              className={
                filter === "all"
                  ? "bg-primary text-white rounded-full px-4 py-1.5 text-sm font-medium"
                  : "text-text-secondary hover:text-text-primary px-4 py-1.5 text-sm"
              }
            >
              {t("dashboard:notifications.studentPage.filterAll")}
            </button>
            <button
              type="button"
              onClick={() => setFilter("unread")}
              className={
                filter === "unread"
                  ? "bg-primary text-white rounded-full px-4 py-1.5 text-sm font-medium"
                  : "text-text-secondary hover:text-text-primary px-4 py-1.5 text-sm"
              }
            >
              {t("dashboard:notifications.studentPage.filterUnread")}
              {unreadCount > 0 && (
                <span className="ml-1.5 inline-flex h-4 min-w-4 items-center justify-center rounded-full bg-danger px-1 text-[10px] font-bold text-white">
                  {unreadCount}
                </span>
              )}
            </button>
            <button
              type="button"
              onClick={() => setFilter("read")}
              className={
                filter === "read"
                  ? "bg-primary text-white rounded-full px-4 py-1.5 text-sm font-medium"
                  : "text-text-secondary hover:text-text-primary px-4 py-1.5 text-sm"
              }
            >
              {t("dashboard:notifications.studentPage.filterRead")}
              {readCount > 0 && (
                <span className="ml-1.5 inline-flex h-4 min-w-4 items-center justify-center rounded-full bg-surface px-1 text-[10px] font-bold text-text-muted">
                  {readCount}
                </span>
              )}
            </button>
          </div>
        </div>

        <div className="flex flex-col">
          {state === "loading" && (
            <div className="py-4 text-body-sm text-text-secondary">
              {t("common:notificationsLoading")}
            </div>
          )}

          {state === "error" && (
            <div className="py-4 text-body-sm text-text-secondary">
              {t("common:notificationsError")}
            </div>
          )}

          {state === "success" && filteredNotifications.length === 0 && (
            <div className="py-4 text-body-sm text-text-secondary">
              {sortedNotifications.length === 0
                ? t("common:notificationsEmpty")
                : t("dashboard:notifications.studentPage.filterEmpty")}
            </div>
          )}

          {state === "success" &&
            filteredNotifications.map((notification) => {
              const isActive = notification.id === selectedNotification?.id;

              return (
                <button
                  key={notification.id}
                  type="button"
                  onClick={() => handleSelectNotification(notification)}
                  className={[
                    "w-full border-b border-border py-4 text-left transition-colors last:border-b-0",
                    isActive ? "bg-primary-subtle" : "hover:bg-surface/50",
                  ].join(" ")}
                >
                  <div className="flex flex-col gap-2">
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div className="flex flex-wrap items-center gap-3">
                        <span
                          className={`inline-flex h-2.5 w-2.5 rounded-full ${notification.read ? "bg-primary" : "bg-danger"}`}
                        />
                        <span
                          className={[
                            "inline-flex rounded-badge px-control-padding-x py-control-padding-y text-micro",
                            notification.read
                              ? "bg-primary-subtle text-primary"
                              : "bg-danger-subtle text-danger-fg",
                          ].join(" ")}
                        >
                          {notification.read
                            ? t("dashboard:notifications.studentPage.read")
                            : t("dashboard:notifications.studentPage.unread")}
                        </span>
                        <span className="text-caption text-text-muted">
                          {formatDate(notification.createdAt)}
                        </span>
                      </div>

                      <button
                        type="button"
                        aria-label={t("dashboard:notifications.studentPage.delete")}
                        onClick={(e) => handleDeleteNotification(e, notification.id)}
                        className="shrink-0 rounded p-1 text-text-muted transition-colors hover:text-danger"
                      >
                        <Trash2 size={14} />
                      </button>
                    </div>

                    <div>
                      <h3 className="text-h3 text-text-primary">
                        {notification.title}
                      </h3>
                      <p className="mt-1 text-body-sm text-text-secondary">
                        {t("dashboard:notifications.studentPage.fromLabel", {
                          email: notification.creatorUserEmail,
                        })}
                      </p>
                    </div>

                    <p className="whitespace-pre-wrap text-body-sm text-text-primary">
                      {notification.message}
                    </p>
                  </div>
                </button>
              );
            })}
        </div>
      </section>
    </div>
  );
}
