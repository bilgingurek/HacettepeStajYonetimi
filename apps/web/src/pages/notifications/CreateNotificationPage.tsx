import { useTranslation } from "react-i18next";
import { NotificationComposer } from "../../features/notifications/NotificationComposer";

interface CreateNotificationPageProps {
  role: "ADMIN" | "COORDINATOR";
}

export function CreateNotificationPage({ role }: CreateNotificationPageProps) {
  const { t } = useTranslation("dashboard");
  const subtitle = t("notifications.page.subtitle");

  return (
    <div className="flex flex-col gap-section-gap">
      <section>
        <h1 className="text-h1 text-text-primary">
          {t("notifications.page.title")}
        </h1>
        {subtitle ? (
          <p className="mt-1 text-body-sm text-text-secondary">
            {subtitle}
          </p>
        ) : null}
      </section>

      <NotificationComposer role={role} />
    </div>
  );
}
