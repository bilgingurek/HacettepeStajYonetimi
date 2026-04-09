import { useEffect, useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { useLocation } from "react-router-dom";
import { listMyNotifications, markNotificationAsRead } from "../../services/notifications";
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
  const [sortOrder, setSortOrder] = useState<"newest" | "oldest">("newest");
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
      [...notifications].sort((left, right) => {
        const delta =
          new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime();
        return sortOrder === "newest" ? delta : -delta;
      }),
    [notifications, sortOrder],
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

  return (
    <div className="flex flex-col gap-section-gap">
      <section>
        <h1 className="text-h1 text-text-primary">
          {t("dashboard:notifications.studentPage.title")}
        </h1>
      </section>

      {actionError && (
        <div className="rounded-card border border-danger-border bg-danger-subtle p-card-padding text-body-sm text-danger-fg shadow-card">
          {t("common:notificationsUpdateError")}
        </div>
      )}

      <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
        <div className="mb-card-gap flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-h3 text-text-primary">
            {t("common:notifications")}
          </h2>

          <div className="flex items-center gap-2">
            <label
              htmlFor="student-notification-sort"
              className="text-body-sm text-text-secondary"
            >
              {t("dashboard:notifications.sort.label")}
            </label>
            <select
              id="student-notification-sort"
              value={sortOrder}
              onChange={(event) =>
                setSortOrder(event.target.value as "newest" | "oldest")
              }
              className="h-10 rounded-control border border-border bg-surface px-3 text-body-sm text-text-primary focus:outline-none focus:shadow-focus"
            >
              <option value="newest">
                {t("dashboard:notifications.sort.newest")}
              </option>
              <option value="oldest">
                {t("dashboard:notifications.sort.oldest")}
              </option>
            </select>
          </div>
        </div>

        <div className="flex flex-col gap-3">
          {state === "loading" && (
            <div className="rounded-control border border-border bg-surface px-control-padding-x py-control-padding-y text-body-sm text-text-secondary">
              {t("common:notificationsLoading")}
            </div>
          )}

          {state === "error" && (
            <div className="rounded-control border border-border bg-surface px-control-padding-x py-control-padding-y text-body-sm text-text-secondary">
              {t("common:notificationsError")}
            </div>
          )}

          {state === "success" && sortedNotifications.length === 0 && (
            <div className="rounded-control border border-border bg-surface px-control-padding-x py-control-padding-y text-body-sm text-text-secondary">
              {t("common:notificationsEmpty")}
            </div>
          )}

          {state === "success" &&
            sortedNotifications.map((notification) => {
              const isActive = notification.id === selectedNotification?.id;
              const statusDotClass = notification.read ? "bg-primary" : "bg-danger";

              return (
                <button
                  key={notification.id}
                  type="button"
                  onClick={() => handleSelectNotification(notification)}
                  className={[
                    "rounded-control border p-card-padding text-left transition-colors",
                    isActive
                      ? "border-primary bg-primary-subtle"
                      : "border-border bg-surface hover:bg-card-hover",
                  ].join(" ")}
                >
                  <div className="flex flex-col gap-4">
                    <div className="flex flex-wrap items-center gap-3">
                      <span
                        className={`inline-flex h-2.5 w-2.5 rounded-full ${statusDotClass}`}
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

                    <div>
                      <h3 className="text-h3 text-text-primary">
                        {notification.title}
                      </h3>
                      <p className="mt-2 text-body-sm text-text-secondary">
                        {t("dashboard:notifications.studentPage.fromLabel", {
                          email: notification.creatorUserEmail,
                        })}
                      </p>
                    </div>

                    <div className="rounded-control border border-border bg-card p-card-padding">
                      <p className="whitespace-pre-wrap text-body text-text-primary">
                        {notification.message}
                      </p>
                    </div>
                  </div>
                </button>
              );
            })}
        </div>
      </section>
    </div>
  );
}
