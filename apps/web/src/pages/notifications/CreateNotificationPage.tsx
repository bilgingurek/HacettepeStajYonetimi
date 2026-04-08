import { useTranslation } from "react-i18next";
import { NotificationComposer } from "../../features/notifications/NotificationComposer";

interface CreateNotificationPageProps {
  role: "ADMIN" | "COORDINATOR";
}

export function CreateNotificationPage({ role }: CreateNotificationPageProps) {
  const { t } = useTranslation("dashboard");

  return (
    <div className="flex flex-col gap-section-gap">
      <section>
        <h1 className="text-h1 text-text-primary">
          {t("notifications.page.title")}
        </h1>
        <p className="mt-1 text-body-sm text-text-secondary">
          {t("notifications.page.subtitle")}
        </p>
      </section>

      <NotificationComposer role={role} />
    </div>
  );
}
