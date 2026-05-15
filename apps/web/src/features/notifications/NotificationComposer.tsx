import { useEffect, useMemo, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useTranslation } from "react-i18next";
import { Button } from "../../components/Button";
import { InputField } from "../../components/InputField";
import {
  createStudentNotification,
  deleteNotificationDispatch,
  listCreatedNotifications,
  listStudentNotificationRecipients,
  updateNotificationDispatch,
} from "../../services/notifications";
import { useAuth } from "../auth/useAuth";
import type { NotificationRecipient, StudentNotification } from "../../types/notification";

const notificationComposerSchema = z.object({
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

interface NotificationDispatchSummary {
  dispatchGroupId: string;
  title: string;
  message: string;
  createdAt: string;
  updatedAt: string;
  recipientCount: number;
  recipientLabels: string[];
  recipientIds: number[];
  defaultRecipientSelection: string;
  isAllRecipients: boolean;
}

export function NotificationComposer({ role }: NotificationComposerProps) {
  const { t, i18n } = useTranslation(["dashboard", "common"]);
  const { token } = useAuth();
  const canSendToAll = role === "ADMIN" || role === "COORDINATOR";
  const [sortOrder, setSortOrder] = useState<"newest" | "oldest">("newest");
  const [recipients, setRecipients] = useState<NotificationRecipient[]>([]);
  const [createdNotifications, setCreatedNotifications] = useState<StudentNotification[]>([]);
  const [recipientsState, setRecipientsState] = useState<
    "idle" | "loading" | "success" | "error"
  >("idle");
  const [createdState, setCreatedState] = useState<
    "idle" | "loading" | "success" | "error"
  >("idle");
  const [editingDispatchId, setEditingDispatchId] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<{
    tone: "success" | "error";
    key: string;
  } | null>(null);
  const [sendToAll, setSendToAll] = useState(canSendToAll);
  const [selectedIds, setSelectedIds] = useState<number[]>([]);
  const [recipientError, setRecipientError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<NotificationComposerFormValues, undefined, NotificationComposerFormData>({
    resolver: zodResolver(notificationComposerSchema),
    defaultValues: {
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

  useEffect(() => {
    if (!token) {
      return;
    }

    let isCancelled = false;
    setCreatedState("loading");

    listCreatedNotifications(token)
      .then((data) => {
        if (isCancelled) {
          return;
        }

        setCreatedNotifications(data);
        setCreatedState("success");
      })
      .catch(() => {
        if (isCancelled) {
          return;
        }

        setCreatedState("error");
      });

    return () => {
      isCancelled = true;
    };
  }, [token]);


  const dispatchSummaries = useMemo<NotificationDispatchSummary[]>(() => {
    const recipientIdSet = new Set(recipients.map((recipient) => recipient.userId));
    const summaries = new Map<string, NotificationDispatchSummary>();

    for (const notification of createdNotifications) {
      const key = notification.dispatchGroupId || `legacy-${notification.id}`;
      const existing = summaries.get(key);

      if (!existing) {
        summaries.set(key, {
          dispatchGroupId: key,
          title: notification.title,
          message: notification.message,
          createdAt: notification.createdAt,
          updatedAt: notification.updatedAt,
          recipientCount: 1,
          recipientLabels: [notification.recipientUserDisplayName],
          recipientIds: [notification.recipientUserId],
          defaultRecipientSelection: String(notification.recipientUserId),
          isAllRecipients: false,
        });
        continue;
      }

      existing.recipientCount += 1;
      existing.updatedAt =
        new Date(existing.updatedAt).getTime() > new Date(notification.updatedAt).getTime()
          ? existing.updatedAt
          : notification.updatedAt;

      if (!existing.recipientIds.includes(notification.recipientUserId)) {
        existing.recipientIds.push(notification.recipientUserId);
      }

      if (!existing.recipientLabels.includes(notification.recipientUserDisplayName)) {
        existing.recipientLabels.push(notification.recipientUserDisplayName);
      }
    }

    return Array.from(summaries.values())
      .map((summary) => {
        const isAllRecipients =
          canSendToAll &&
          recipients.length > 0 &&
          summary.recipientIds.length === recipients.length &&
          summary.recipientIds.every((recipientId) => recipientIdSet.has(recipientId));

        return {
          ...summary,
          isAllRecipients,
          defaultRecipientSelection: isAllRecipients
            ? "__all__"
            : String(summary.recipientIds[0] ?? 0),
        };
      })
      .sort((left, right) => {
        const delta =
          new Date(right.updatedAt).getTime() - new Date(left.updatedAt).getTime();
        return sortOrder === "newest" ? delta : -delta;
      });
  }, [canSendToAll, createdNotifications, recipients, sortOrder]);

  const editingSummary = useMemo(
    () =>
      dispatchSummaries.find((summary) => summary.dispatchGroupId === editingDispatchId) ?? null,
    [dispatchSummaries, editingDispatchId],
  );

  useEffect(() => {
    if (editingDispatchId && !editingSummary) {
      setEditingDispatchId(null);
      reset({
        title: "",
        message: "",
      });
    }
  }, [editingDispatchId, editingSummary, reset]);

  const formatDateTime = (value: string) => {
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

  const resetComposer = () => {
    setEditingDispatchId(null);
    setSendToAll(canSendToAll);
    setSelectedIds([]);
    setRecipientError(null);
    reset({ title: "", message: "" });
  };

  const refreshCreatedNotifications = async () => {
    if (!token) {
      return;
    }

    const data = await listCreatedNotifications(token);
    setCreatedNotifications(data);
    setCreatedState("success");
  };

  const startEditing = (summary: NotificationDispatchSummary) => {
    setEditingDispatchId(summary.dispatchGroupId);
    setFeedback(null);
    setRecipientError(null);
    reset({ title: summary.title, message: summary.message });
  };

  const handleDelete = async (dispatchGroupId: string) => {
    if (!token) {
      return;
    }

    if (!window.confirm(t("dashboard:notifications.manage.deleteConfirm"))) {
      return;
    }

    setFeedback(null);

    try {
      await deleteNotificationDispatch(token, dispatchGroupId);
      await refreshCreatedNotifications();

      if (editingDispatchId === dispatchGroupId) {
        resetComposer();
      }

      setFeedback({
        tone: "success",
        key: "dashboard:notifications.manage.deleted",
      });
    } catch {
      setFeedback({
        tone: "error",
        key: "dashboard:notifications.manage.deleteError",
      });
    }
  };

  const onSubmit = async (data: NotificationComposerFormData) => {
    if (!token) {
      setFeedback({ tone: "error", key: "dashboard:notifications.form.error" });
      return;
    }

    if (!editingDispatchId && !sendToAll && selectedIds.length === 0) {
      setRecipientError(t("dashboard:notifications.form.recipientRequired"));
      return;
    }

    setFeedback(null);

    try {
      if (editingDispatchId) {
        await updateNotificationDispatch(token, editingDispatchId, {
          title: data.title.trim(),
          message: data.message.trim(),
        });
      } else {
        await createStudentNotification(token, {
          recipientUserIds: sendToAll ? undefined : selectedIds,
          sendToAll,
          title: data.title.trim(),
          message: data.message.trim(),
        });
      }

      await refreshCreatedNotifications();
      setFeedback({
        tone: "success",
        key: editingDispatchId
          ? "dashboard:notifications.manage.updated"
          : "dashboard:notifications.form.success",
      });
      resetComposer();
    } catch {
      setFeedback({
        tone: "error",
        key: editingDispatchId
          ? "dashboard:notifications.manage.updateError"
          : "dashboard:notifications.form.error",
      });
    }
  };

  const formSubtitle = t("dashboard:notifications.form.subtitle");

  return (
    <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
      <div className="flex flex-col gap-card-gap">
        <div className="flex flex-col gap-2">
          <div className="inline-flex w-fit rounded-badge bg-primary-subtle px-control-padding-x py-control-padding-y text-micro text-primary">
            {t(`dashboard:notifications.roles.${role}`)}
          </div>
          <div>
            <h2 className="text-h2 text-text-primary">
              {editingDispatchId
                ? t("dashboard:notifications.form.editTitle")
                : t("dashboard:notifications.form.title")}
            </h2>
            {formSubtitle ? (
              <p className="mt-1 text-body-sm text-text-secondary">
                {formSubtitle}
              </p>
            ) : null}
          </div>
        </div>

        {editingSummary ? (
          <div className="rounded-control border border-border bg-primary-subtle px-control-padding-x py-control-padding-y text-body-sm text-text-primary">
            {t("dashboard:notifications.manage.editModeHint", {
              recipient: editingSummary.isAllRecipients
                ? t("dashboard:notifications.manage.allRecipients")
                : editingSummary.recipientLabels[0] ?? "",
            })}
          </div>
        ) : null}

        {feedback ? (
          <div
            className={[
              "rounded-control border px-control-padding-x py-control-padding-y text-body-sm text-text-primary",
              feedback.tone === "success"
                ? "border-border bg-success-subtle"
                : "border-border bg-danger-subtle",
            ].join(" ")}
          >
            {t(feedback.key)}
          </div>
        ) : null}

        <div className="grid gap-content-gap xl:grid-cols-[minmax(0,2fr)_minmax(280px,320px)]">
          <form
            onSubmit={handleSubmit(onSubmit)}
            className="flex flex-col gap-form-field-gap"
            noValidate
          >
            {!editingDispatchId && (
              <div className="flex flex-col gap-form-label-gap">
                <label className="text-label text-text-primary">
                  {t("dashboard:notifications.form.recipientLabel")}
                </label>

                {/* Send to All toggle */}
                {canSendToAll && (
                  <div className="flex items-center gap-3">
                    <button
                      type="button"
                      role="switch"
                      aria-checked={sendToAll}
                      onClick={() => {
                        setSendToAll((prev) => !prev);
                        setSelectedIds([]);
                        setRecipientError(null);
                      }}
                      className={[
                        "relative inline-flex h-6 w-11 shrink-0 cursor-pointer rounded-full border-2 border-transparent transition-colors focus:outline-none focus:shadow-focus",
                        sendToAll ? "bg-primary" : "bg-slate-300",
                      ].join(" ")}
                    >
                      <span
                        className={[
                          "pointer-events-none inline-block h-5 w-5 rounded-full bg-white shadow-sm ring-0 transition-transform",
                          sendToAll ? "translate-x-5" : "translate-x-0",
                        ].join(" ")}
                      />
                    </button>
                    <span className="text-body-sm text-text-primary">
                      {t("dashboard:notifications.form.allRecipientsOption")}
                    </span>
                  </div>
                )}

                {/* Individual recipient checkboxes */}
                {!sendToAll && (
                  <div className="max-h-52 overflow-y-auto rounded-control border border-border bg-surface">
                    {recipientsState === "loading" && (
                      <div className="px-3 py-3 text-body-sm text-text-muted">
                        {t("dashboard:notifications.form.recipientLoading")}
                      </div>
                    )}
                    {recipientsState === "success" && recipients.length === 0 && (
                      <div className="px-3 py-3 text-body-sm text-text-muted">
                        {t("dashboard:notifications.form.recipientPlaceholder")}
                      </div>
                    )}
                    {recipientsState === "success" &&
                      recipients.map((recipient) => (
                        <label
                          key={recipient.userId}
                          className="flex cursor-pointer items-center gap-2.5 px-3 py-2 hover:bg-card"
                        >
                          <input
                            type="checkbox"
                            checked={selectedIds.includes(recipient.userId)}
                            onChange={(e) => {
                              setSelectedIds((prev) =>
                                e.target.checked
                                  ? [...prev, recipient.userId]
                                  : prev.filter((id) => id !== recipient.userId),
                              );
                              setRecipientError(null);
                            }}
                            className="h-4 w-4 rounded border-border accent-primary"
                          />
                          <span className="text-body-sm text-text-primary">
                            {recipient.displayName}
                          </span>
                          <span className="text-caption text-text-muted">
                            ({recipient.email})
                          </span>
                        </label>
                      ))}
                  </div>
                )}

                {recipientError && (
                  <span className="text-body-sm text-danger">{recipientError}</span>
                )}
              </div>
            )}

            <InputField
              label={t("dashboard:notifications.form.subjectLabel")}
              placeholder={t("dashboard:notifications.form.subjectPlaceholder")}
              error={
                errors.title
                  ? t(
                      errors.title.message ??
                        "dashboard:notifications.form.titleRequired",
                    )
                  : undefined
              }
              {...register("title")}
            />

            <div className="flex flex-col gap-form-label-gap">
              <label className="text-label text-text-primary">
                {t("dashboard:notifications.form.messageLabel")}
              </label>
              <textarea
                rows={6}
                className={[
                  "resize-y rounded-control border border-border bg-surface px-control-padding-x py-control-padding-y text-body text-text-primary",
                  "focus:outline-none focus:shadow-focus",
                  errors.message ? "border-danger" : "",
                ]
                  .filter(Boolean)
                  .join(" ")}
                placeholder={t("dashboard:notifications.form.messagePlaceholder")}
                {...register("message")}
              />
              {errors.message ? (
                <span className="text-body-sm text-danger">
                  {t(
                    errors.message.message ??
                      "dashboard:notifications.form.messageRequired",
                  )}
                </span>
              ) : null}
            </div>

            {!editingDispatchId && recipientsState === "error" ? (
              <div className="rounded-control border border-border bg-warning-subtle px-control-padding-x py-control-padding-y text-body-sm text-text-primary">
                {t("dashboard:notifications.form.recipientError")}
              </div>
            ) : null}

            <div className="flex flex-wrap justify-end gap-3">
              {editingDispatchId ? (
                <Button
                  type="button"
                  variant="secondary"
                  onClick={resetComposer}
                >
                  {t("common:cancel")}
                </Button>
              ) : null}
              <Button
                type="submit"
                loading={isSubmitting}
                disabled={!editingDispatchId && recipientsState === "loading"}
              >
                {editingDispatchId
                  ? t("dashboard:notifications.manage.saveChanges")
                  : t("dashboard:notifications.form.submit")}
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
          </aside>
        </div>

        <section className="rounded-control border border-border bg-surface p-card-padding">
          <div className="mb-card-gap flex flex-wrap items-center justify-between gap-3">
            <h3 className="text-h3 text-text-primary">
              {t("dashboard:notifications.manage.title")}
            </h3>
            <div className="flex items-center gap-2">
              <label
                htmlFor="notification-manage-sort"
                className="text-body-sm text-text-secondary"
              >
                {t("dashboard:notifications.sort.label")}
              </label>
              <select
                id="notification-manage-sort"
                value={sortOrder}
                onChange={(event) =>
                  setSortOrder(event.target.value as "newest" | "oldest")
                }
                className="h-10 rounded-control border border-border bg-card px-3 text-body-sm text-text-primary focus:outline-none focus:shadow-focus"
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
            {createdState === "loading" ? (
              <div className="rounded-control border border-border bg-card px-control-padding-x py-control-padding-y text-body-sm text-text-secondary">
                {t("dashboard:notifications.manage.loading")}
              </div>
            ) : null}

            {createdState === "error" ? (
              <div className="rounded-control border border-border bg-card px-control-padding-x py-control-padding-y text-body-sm text-text-secondary">
                {t("dashboard:notifications.manage.loadError")}
              </div>
            ) : null}

            {createdState === "success" && dispatchSummaries.length === 0 ? (
              <div className="rounded-control border border-border bg-card px-control-padding-x py-control-padding-y text-body-sm text-text-secondary">
                {t("dashboard:notifications.manage.empty")}
              </div>
            ) : null}

            {createdState === "success"
              ? dispatchSummaries.map((summary) => {
                  const isEditing = summary.dispatchGroupId === editingDispatchId;
                  const recipientSummary = summary.isAllRecipients
                    ? t("dashboard:notifications.manage.allRecipients")
                    : summary.recipientCount === 1
                      ? summary.recipientLabels[0]
                      : t("dashboard:notifications.manage.recipientCount", {
                          count: summary.recipientCount,
                        });

                  return (
                    <article
                      key={summary.dispatchGroupId}
                      className={[
                        "rounded-control border p-card-padding transition-colors",
                        isEditing
                          ? "border-primary bg-primary-subtle"
                          : "border-border bg-card",
                      ].join(" ")}
                    >
                      <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
                        <div className="min-w-0 flex-1">
                          <div className="flex flex-wrap items-center gap-2">
                            <h4 className="text-h4 text-text-primary">
                              {summary.title}
                            </h4>
                            {isEditing ? (
                              <span className="rounded-badge bg-card px-2 py-1 text-micro text-primary">
                                {t("dashboard:notifications.manage.editing")}
                              </span>
                            ) : null}
                          </div>
                          <p className="mt-2 text-body-sm text-text-secondary">
                            {t("dashboard:notifications.manage.recipientLabel", {
                              recipient: recipientSummary,
                            })}
                          </p>
                          <p className="mt-1 text-caption text-text-muted">
                            {t("dashboard:notifications.manage.updatedAtLabel", {
                              value: formatDateTime(summary.updatedAt),
                            })}
                          </p>
                          <div className="mt-3 rounded-control border border-border bg-surface p-control-padding-y px-control-padding-x">
                            <p className="whitespace-pre-wrap text-body-sm text-text-primary">
                              {summary.message}
                            </p>
                          </div>
                        </div>

                        <div className="flex shrink-0 items-center gap-2">
                          <Button
                            type="button"
                            variant={isEditing ? "primary" : "secondary"}
                            onClick={() => startEditing(summary)}
                          >
                            {t("dashboard:notifications.manage.edit")}
                          </Button>
                          <button
                            type="button"
                            onClick={() => void handleDelete(summary.dispatchGroupId)}
                            className="h-11 rounded-control border border-border px-4 text-sm font-semibold text-danger transition-colors hover:bg-danger-subtle"
                          >
                            {t("dashboard:notifications.manage.delete")}
                          </button>
                        </div>
                      </div>
                    </article>
                  );
                })
              : null}
          </div>
        </section>
      </div>
    </section>
  );
}
