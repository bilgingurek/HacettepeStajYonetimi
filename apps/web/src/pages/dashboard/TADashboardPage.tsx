import { useNavigate } from "react-router-dom";
import { ClipboardList } from "lucide-react";
import { Button } from "../../components/Button";

export function TADashboardPage() {
    const navigate = useNavigate();

    return (
        <div className="flex flex-col gap-section-gap">
            <section>
                <h1 className="text-h1 text-text-primary">Teaching Assistant Dashboard</h1>
                <p className="mt-1 text-body-sm text-text-secondary">
                    Support reviews, track assigned submissions, and provide feedback.
                </p>
            </section>

            <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                <div className="flex items-start justify-between gap-4">
                    <div className="flex items-start gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-control bg-primary-subtle text-primary">
                            <ClipboardList size={18} />
                        </div>
                        <div>
                            <h2 className="text-h3 text-text-primary">Application Reviews</h2>
                            <p className="mt-1 text-body-sm text-text-secondary">
                                Review submitted internship applications from students.
                            </p>
                        </div>
                    </div>
                    <Button onClick={() => navigate("/coordinator/applications")}>
                        Review Applications
                    </Button>
                </div>
            </div>

            <div className="grid grid-cols-2 gap-content-gap">
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Feedback Queue</h2>
                    <p className="mt-2 text-body-sm text-text-secondary">
                        Revision requests and feedback tasks will appear in this area.
                    </p>
                </div>
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Recent Activity</h2>
                    <p className="mt-2 text-body-sm text-text-secondary">
                        Recently reviewed applications will be shown here.
                    </p>
                </div>
            </div>
        </div>
    );
}