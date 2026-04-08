import { useEffect, useMemo, useState } from "react";
import { useTranslation } from "react-i18next";
import { listMyNotifications, markNotificationAsRead } from "../../services/notifications";
import { useAuth } from "../../features/auth/useAuth";
import type { StudentNotification } from "../../types/notification";

export function StudentNotificationsPage() {
  const { t, i18n } = useTranslation(["dashboard", "common"]);
  const { token } = useAuth();
  const [notifications, setNotifications] = useState<StudentNotification[]>([]);
  const [selectedNotificationId, setSelectedNotificationId] = useState<number | null>(null);
  const [state, setState] = useState<"loading" | "success" | "error">("loading");
  const [actionError, setActionError] = useState(false);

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
        setSelectedNotificationId((current) => current ?? data[0]?.id ?? null);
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
  }, [token]);

  const selectedNotification = useMemo(
    () =>
      notifications.find((notification) => notification.id === selectedNotificationId) ??
      notifications[0] ??
      null,
    [notifications, selectedNotificationId],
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

  return (
    <div className="flex flex-col gap-section-gap">
      <section>
        <h1 className="text-h1 text-text-primary">
          {t("dashboard:notifications.studentPage.title")}
        </h1>
        <p className="mt-1 text-body-sm text-text-secondary">
          {t("dashboard:notifications.studentPage.subtitle")}
        </p>
      </section>

      {actionError && (
        <div className="rounded-card border border-danger-border bg-danger-subtle p-card-padding text-body-sm text-danger-fg shadow-card">
          {t("common:notificationsUpdateError")}
        </div>
      )}

      <div className="grid gap-content-gap lg:grid-cols-[minmax(0,360px)_minmax(0,1fr)]">
        <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
          <div className="mb-card-gap flex items-center justify-between gap-3">
            <div>
              <h2 className="text-h3 text-text-primary">
                {t("common:notifications")}
              </h2>
              <p className="mt-1 text-body-sm text-text-secondary">
                {t("common:notificationsSubtitle")}
              </p>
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

            {state === "success" && notifications.length === 0 && (
              <div className="rounded-control border border-border bg-surface px-control-padding-x py-control-padding-y text-body-sm text-text-secondary">
                {t("common:notificationsEmpty")}
              </div>
            )}

            {state === "success" &&
              notifications.map((notification) => {
                const isActive = notification.id === selectedNotification?.id;
                const statusDotClass = notification.read ? "bg-primary" : "bg-danger";

                return (
                  <button
                    key={notification.id}
                    type="button"
                    onClick={() => handleSelectNotification(notification)}
                    className={[
                      "rounded-control border px-control-padding-x py-control-padding-y text-left transition-colors",
                      isActive
                        ? "border-primary bg-primary-subtle"
                        : "border-border bg-surface hover:bg-card-hover",
                    ].join(" ")}
                  >
                    <div className="flex items-start gap-3">
                      <span
                        className={`mt-1 inline-flex h-2.5 w-2.5 rounded-full ${statusDotClass}`}
                      />
                      <div className="min-w-0">
                        <div className="flex items-center gap-2">
                          <p className="text-body-sm text-text-primary">
                            {notification.title}
                          </p>
                          <span className="rounded-badge bg-card px-2 py-1 text-micro text-text-secondary">
                            {notification.read
                              ? t("dashboard:notifications.studentPage.read")
                              : t("dashboard:notifications.studentPage.unread")}
                          </span>
                        </div>
                        <p className="mt-1 line-clamp-2 text-body-sm text-text-secondary">
                          {notification.message}
                        </p>
                        <p className="mt-2 text-caption text-text-muted">
                          {formatDate(notification.createdAt)}
                        </p>
                      </div>
                    </div>
                  </button>
                );
              })}
          </div>
        </section>

        <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
          {!selectedNotification ? (
            <div className="rounded-control border border-border bg-surface p-card-padding text-body-sm text-text-secondary">
              {t("dashboard:notifications.studentPage.emptySelection")}
            </div>
          ) : (
            <div className="flex flex-col gap-card-gap">
              <div className="flex flex-wrap items-center gap-3">
                <span
                  className={[
                    "inline-flex rounded-badge px-control-padding-x py-control-padding-y text-micro",
                    selectedNotification.read
                      ? "bg-primary-subtle text-primary"
                      : "bg-danger-subtle text-danger-fg",
                  ].join(" ")}
                >
                  {selectedNotification.read
                    ? t("dashboard:notifications.studentPage.read")
                    : t("dashboard:notifications.studentPage.unread")}
                </span>
                <span className="text-caption text-text-muted">
                  {formatDate(selectedNotification.createdAt)}
                </span>
              </div>

              <div>
                <h2 className="text-h2 text-text-primary">
                  {selectedNotification.title}
                </h2>
                <p className="mt-2 text-body-sm text-text-secondary">
                  {t("dashboard:notifications.studentPage.fromLabel", {
                    email: selectedNotification.creatorUserEmail,
                  })}
                </p>
              </div>

              <div className="rounded-control border border-border bg-surface p-card-padding">
                <p className="whitespace-pre-wrap text-body text-text-primary">
                  {selectedNotification.message}
                </p>
              </div>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
