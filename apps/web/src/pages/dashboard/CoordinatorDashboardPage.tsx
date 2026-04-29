import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { Button } from "../../components/Button";
import { ClipboardList } from "lucide-react";

export function CoordinatorDashboardPage() {
    const { t } = useTranslation("dashboard");
    const navigate = useNavigate();

    return (
        <div className="flex flex-col gap-section-gap">
            <section>
                <h1 className="text-h1 text-text-primary">{t("coordinator.title")}</h1>
                <p className="mt-1 text-body-sm text-text-secondary">
                    {t("coordinator.subtitle")}
                </p>
            </section>

            <section className="rounded-card border border-border bg-card p-card-padding shadow-card">
                <div className="flex flex-col gap-card-gap lg:flex-row lg:items-center lg:justify-between">
                    <div className="max-w-[40rem]">
                        <div className="inline-flex rounded-badge bg-primary-subtle px-control-padding-x py-control-padding-y text-micro text-primary">
                            {t("notifications.roles.COORDINATOR")}
                        </div>
                        <h2 className="mt-3 text-h2 text-text-primary">
                            {t("notifications.cta.title")}
                        </h2>
                        <p className="mt-2 text-body-sm text-text-secondary">
                            {t("notifications.cta.description")}
                        </p>
                    </div>

                    <div className="flex justify-start lg:justify-end">
                        <Button
                            type="button"
                            onClick={() => navigate("/coordinator/notifications/create")}
                        >
                            {t("notifications.cta.button")}
                        </Button>
                    </div>
                </div>
            </section>

            <div className="grid gap-content-gap lg:grid-cols-3">
                <div className="flex flex-col gap-content-gap lg:col-span-2">
                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <div className="flex items-start justify-between gap-4">
                            <div className="flex items-start gap-3">
                                <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
                                    <ClipboardList size={18} />
                                </div>
                                <div>
                                    <h2 className="text-h3 text-text-primary">{t("coordinator.pendingReviewsTitle")}</h2>
                                    <p className="mt-1 text-body-sm text-text-secondary">
                                        {t("coordinator.pendingReviewsDesc")}
                                    </p>
                                </div>
                            </div>
                            <Button onClick={() => navigate("/coordinator/applications")}>
                                {t("review.reviewApplicationsBtn")}
                            </Button>
                        </div>
                    </div>

                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">{t("coordinator.ruleValidationTitle")}</h2>
                        <p className="mt-2 text-body text-text-secondary">
                            {t("coordinator.ruleValidationDesc")}
                        </p>
                    </div>
                </div>

                <div className="flex flex-col gap-content-gap">
                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">{t("coordinator.submissionDeadlinesTitle")}</h2>
                        <p className="mt-2 text-body-sm text-text-secondary">
                            {t("coordinator.submissionDeadlinesDesc")}
                        </p>
                    </div>
                </div>
            </div>
        </div>
    );
}
