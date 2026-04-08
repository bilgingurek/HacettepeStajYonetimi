import { useEffect, useMemo, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useTranslation } from "react-i18next";
import { Button } from "../../components/Button";
import { InputField } from "../../components/InputField";
import {
  createStudentNotification,
  listStudentNotificationRecipients,
} from "../../services/notifications";
import { useAuth } from "../auth/useAuth";
import type { NotificationRecipient } from "../../types/notification";

const notificationComposerSchema = z.object({
  recipientUserId: z.coerce.number().positive("dashboard:notifications.form.recipientRequired"),
  title: z
    .string()
    .trim()
    .min(1, "dashboard:notifications.form.titleRequired")
    .max(150, "dashboard:notifications.form.titleTooLong"),
  message: z
    .string()
    .trim()
    .min(1, "dashboard:notifications.form.messageRequired")
    .max(5000, "dashboard:notifications.form.messageTooLong"),
});

type NotificationComposerFormValues = z.input<typeof notificationComposerSchema>;
type NotificationComposerFormData = z.output<typeof notificationComposerSchema>;

interface NotificationComposerProps {
  role: "ADMIN" | "COORDINATOR";
}

export function NotificationComposer({ role }: NotificationComposerProps) {
  const { t } = useTranslation(["dashboard", "common"]);
  const { token } = useAuth();
  const [recipients, setRecipients] = useState<NotificationRecipient[]>([]);
  const [recipientsState, setRecipientsState] = useState<
    "idle" | "loading" | "success" | "error"
  >("idle");
  const [submitState, setSubmitState] = useState<"idle" | "success" | "error">("idle");

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<NotificationComposerFormValues, undefined, NotificationComposerFormData>({
    resolver: zodResolver(notificationComposerSchema),
    defaultValues: {
      recipientUserId: "0",
      title: "",
      message: "",
    },
  });

  useEffect(() => {
    if (!token) {
      return;
    }

    let isCancelled = false;
    setRecipientsState("loading");

    listStudentNotificationRecipients(token)
      .then((data) => {
        if (isCancelled) {
          return;
        }

        setRecipients(data);
        setRecipientsState("success");
      })
      .catch(() => {
        if (isCancelled) {
          return;
        }

        setRecipientsState("error");
      });

    return () => {
      isCancelled = true;
    };
  }, [token]);

  const recipientOptions = useMemo(
    () =>
      recipients.map((recipient) => ({
        value: String(recipient.userId),
        label: `${recipient.displayName} (${recipient.email})`,
      })),
    [recipients],
  );

  const onSubmit = async (data: NotificationComposerFormData) => {
    if (!token) {
      setSubmitState("error");
      return;
    }

    setSubmitState("idle");

    try {
      await createStudentNotification(token, {
        recipientUserId: data.recipientUserId,
        title: data.title.trim(),
        message: data.message.trim(),
      });

      reset({
        recipientUserId: "0",
        title: "",
        message: "",
      });
      setSubmitState("success");
    } catch {
      setSubmitState("error");
    }
  };

  return (
    <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
      <div className="flex flex-col gap-card-gap">
        <div className="flex flex-col gap-2">
          <div className="inline-flex w-fit rounded-badge bg-primary-subtle px-control-padding-x py-control-padding-y text-micro text-primary">
            {t(`dashboard:notifications.roles.${role}`)}
          </div>
          <div>
            <h2 className="text-h2 text-text-primary">
              {t("dashboard:notifications.form.title")}
            </h2>
            <p className="mt-1 text-body-sm text-text-secondary">
              {t("dashboard:notifications.form.subtitle")}
            </p>
          </div>
        </div>

        <div className="grid gap-content-gap lg:grid-cols-3">
          <form
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col gap-form-field-gap lg:col-span-2"
            noValidate
          >
            <div className="flex flex-col gap-form-label-gap">
              <label className="text-label text-text-primary">
                {t("dashboard:notifications.form.recipientLabel")}
              </label>
              <select
                className={[
                  "h-11 rounded-control border border-border bg-surface px-control-padding-x text-body text-text-primary",
                  "focus:outline-none focus:shadow-focus",
                  errors.recipientUserId ? "border-danger" : "",
                ]
                  .filter(Boolean)
                  .join(" ")}
                defaultValue="0"
                {...register("recipientUserId")}
              >
                <option value="0">
                  {recipientsState === "loading"
                    ? t("dashboard:notifications.form.recipientLoading")
                    : t("dashboard:notifications.form.recipientPlaceholder")}
                </option>
                {recipientOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
              {errors.recipientUserId && (
                <span className="text-body-sm text-danger">
                  {t(errors.recipientUserId.message ?? "dashboard:notifications.form.recipientRequired")}
                </span>
              )}
            </div>

            <InputField
              label={t("dashboard:notifications.form.subjectLabel")}
              placeholder={t("dashboard:notifications.form.subjectPlaceholder")}
              error={errors.title ? t(errors.title.message ?? "dashboard:notifications.form.titleRequired") : undefined}
              {...register("title")}
            />

            <div className="flex flex-col gap-form-label-gap">
              <label className="text-label text-text-primary">
                {t("dashboard:notifications.form.messageLabel")}
              </label>
              <textarea
                rows={6}
                className={[
                  "rounded-control border border-border bg-surface px-control-padding-x py-control-padding-y text-body text-text-primary",
                  "focus:outline-none focus:shadow-focus",
                  errors.message ? "border-danger" : "",
                ]
                  .filter(Boolean)
                  .join(" ")}
                placeholder={t("dashboard:notifications.form.messagePlaceholder")}
                {...register("message")}
              />
              {errors.message && (
                <span className="text-body-sm text-danger">
                  {t(errors.message.message ?? "dashboard:notifications.form.messageRequired")}
                </span>
              )}
            </div>

            {submitState === "success" && (
              <div className="rounded-control border border-border bg-success-subtle px-control-padding-x py-control-padding-y text-body-sm text-text-primary">
                {t("dashboard:notifications.form.success")}
              </div>
            )}

            {submitState === "error" && (
              <div className="rounded-control border border-border bg-danger-subtle px-control-padding-x py-control-padding-y text-body-sm text-text-primary">
                {t("dashboard:notifications.form.error")}
              </div>
            )}

            {recipientsState === "error" && (
              <div className="rounded-control border border-border bg-warning-subtle px-control-padding-x py-control-padding-y text-body-sm text-text-primary">
                {t("dashboard:notifications.form.recipientError")}
              </div>
            )}

            <div className="flex justify-end">
              <Button
                type="submit"
                loading={isSubmitting}
                disabled={recipientsState !== "success"}
              >
                {t("dashboard:notifications.form.submit")}
              </Button>
            </div>
          </form>

          <aside className="flex flex-col gap-card-gap rounded-control border border-border bg-surface p-card-padding">
            <div>
              <p className="text-h3 text-text-primary">
                {t("dashboard:notifications.panel.recipientCountTitle")}
              </p>
              <p className="mt-1 text-body-sm text-text-secondary">
                {t("dashboard:notifications.panel.recipientCountDesc")}
              </p>
            </div>

            <div className="rounded-control border border-border bg-card p-card-padding">
              <p className="text-display text-text-primary">{recipients.length}</p>
              <p className="mt-1 text-caption text-text-muted">
                {t("dashboard:notifications.panel.recipientCountValue")}
              </p>
            </div>

            <div className="rounded-control border border-border bg-card p-card-padding">
              <p className="text-h4 text-text-primary">
                {t("dashboard:notifications.panel.tipTitle")}
              </p>
              <p className="mt-2 text-body-sm text-text-secondary">
                {t("dashboard:notifications.panel.tipBody")}
              </p>
            </div>
          </aside>
        </div>
      </div>
    </section>
  );
}
