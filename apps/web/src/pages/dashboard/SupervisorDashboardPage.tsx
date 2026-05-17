import { useTranslation } from "react-i18next";

export function SupervisorDashboardPage(){
    const { t } = useTranslation("dashboard");

    return (
        <div className="space-y-6">
                <div className="grid grid-cols-2 gap-6">
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">{t("supervisor.assignedStudentsTitle")}</h2>
                </div>

                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">{t("supervisor.evaluationFormsTitle")}</h2>
                </div>
            </div>
        </div>
    );
}