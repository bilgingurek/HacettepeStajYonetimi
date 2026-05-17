import { useNavigate } from "react-router-dom";
import { ClipboardList } from "lucide-react";
import { Button } from "../../components/Button";
import { useTranslation } from "react-i18next";

export function TADashboardPage() {
    const navigate = useNavigate();
    const { t } = useTranslation("dashboard");

    return (
        <div className="flex flex-col gap-section-gap">
            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                <div className="flex items-start justify-between gap-4">
                    <div className="flex items-start gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
                            <ClipboardList size={18} />
                        </div>
                        <div>
                            <h2 className="text-h3 text-text-primary">{t("ta.applicationReviewsTitle")}</h2>
                        </div>
                    </div>
                    <Button onClick={() => navigate("/coordinator/applications")}>
                        {t("ta.reviewApplicationsBtn")}
                    </Button>
                </div>
            </div>

            <div className="grid grid-cols-2 gap-content-gap">
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">{t("ta.feedbackQueueTitle")}</h2>
                </div>
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">{t("ta.recentActivityTitle")}</h2>
                </div>
            </div>
        </div>
    );
}