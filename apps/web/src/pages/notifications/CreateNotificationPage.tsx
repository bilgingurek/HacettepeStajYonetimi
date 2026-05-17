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
      {subtitle ? (
        <p className="text-body-sm text-text-secondary">
          {subtitle}
        </p>
      ) : null}

      <NotificationComposer role={role} />
    </div>
  );
}
