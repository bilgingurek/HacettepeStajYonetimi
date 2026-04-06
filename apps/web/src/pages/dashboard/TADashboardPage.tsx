export function TADashboardPage() {
    return (
        <div className="space-y-6">
            <section>
                <h1 className="text-h1 text-text-primary">Teaching Assistant Dashboard</h1>
                <p className="mt-1 text-body-sm text-text-secondary">
                    Support reviews, track assigned submissions, and provide feedback.
                </p>
            </section>

            <div className="grid grid-cols-2 gap-6">
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Assigned Reviews</h2>
                    <p className="mt-2 text-body text-text-secondary">
                        Internships assigned for TA review will be shown here.
                    </p>
                </div>

                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Feedback Queue</h2>
                    <p className="mt-2 text-body text-text-secondary">
                        Revision requests and feedback tasks will appear in this area.
                    </p>
                </div>
            </div>
        </div>
    );
}