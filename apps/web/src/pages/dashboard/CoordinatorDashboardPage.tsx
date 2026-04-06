export function CoordinatorDashboardPage() {
    return (
        <div className="space-y-6">
            <section>
                <h1 className="text-h1 text-text-primary">Coordinator Dashboard</h1>
                <p className="mt-1 text-body-sm text-text-secondary">
                    Review internship workflows, deadlines, and compliance summaries.
                </p>
            </section>

            <div className="grid grid-cols-3 gap-6">
                <div className="col-span-2 space-y-6">
                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">Pending Reviews</h2>
                        <p className="mt-2 text-body text-text-secondary">
                            Internships awaiting coordinator review will appear here.
                        </p>
                    </div>

                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">Rule Validation Summary</h2>
                        <p className="mt-2 text-body text-text-secondary">
                            Failed rules, warnings and approval blockers will be listed here.
                        </p>
                    </div>
                </div>

                <div className="space-y-6">
                    <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                        <h2 className="text-h3 text-text-primary">Submission Deadlines</h2>
                        <p className="mt-2 text-body-sm text-text-secondary">
                            Manage active academic periods and important deadlines.
                        </p>
                    </div>
                </div>
            </div>
        </div>
    );
}