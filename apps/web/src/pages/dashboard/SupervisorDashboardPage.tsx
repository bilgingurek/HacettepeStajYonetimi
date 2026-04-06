export function SupervisorDashboardPage(){
    return (
        <div className="space-y-6">
            <section>
                <h1 className="text-h1 text-text-primary">Supervisor Dashboard</h1>
                <p className="mt-1 text-body-sm text-text-secondary">
                    Review assigned interns and complete evaluation steps.
                </p>
            </section>

            <div className="grid grid-cols-2 gap-6">
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Assigned Students</h2>
                    <p className="mt-2 text-body text-text-secondary">
                        Active internship students under your supervision will appear here.
                    </p>
                </div>

                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Evaluation Forms</h2>
                    <p className="mt-2 text-body text-text-secondary">
                        Internship result and report evaluation documents will be managed here.
                    </p>
                </div>
            </div>
        </div>
    );
}