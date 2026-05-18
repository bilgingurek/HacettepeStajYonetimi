import { useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { ClipboardCheck } from "lucide-react";
import { Button } from "../../components/Button";

export function SupervisorDashboardPage(){
    const { t } = useTranslation("dashboard");
    const navigate = useNavigate();

    return (
        <div className="mx-auto max-w-6xl space-y-6 pb-16">
            <header>
                <h1 className="text-h1 text-text-primary">{t("supervisor.title")}</h1>
                <p className="mt-1 text-body-sm text-text-secondary">{t("supervisor.subtitle")}</p>
            </header>

            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                <div className="flex items-start justify-between gap-4">
                    <div className="flex items-start gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
                            <ClipboardCheck size={18} />
                        </div>
                        <div>
                            <h2 className="text-h3 text-text-primary">{t("supervisor.reviewEntryTitle")}</h2>
                            <p className="mt-1 text-body-sm text-text-secondary">{t("supervisor.reviewEntryDesc")}</p>
                        </div>
                    </div>
                    <Button onClick={() => navigate("/supervisor/evaluations")}>
                        {t("supervisor.reviewEntryButton")}
                    </Button>
                </div>
            </div>

            <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">{t("supervisor.assignedStudentsTitle")}</h2>
                    <p className="mt-2 text-body-sm text-text-secondary">{t("supervisor.assignedStudentsDesc")}</p>
                </div>

                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">{t("supervisor.evaluationFormsTitle")}</h2>
                    <p className="mt-2 text-body-sm text-text-secondary">{t("supervisor.evaluationFormsDesc")}</p>
                </div>
            </div>
        </div>
    );
}
