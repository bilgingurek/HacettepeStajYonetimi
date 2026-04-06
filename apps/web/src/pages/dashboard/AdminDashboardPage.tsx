export function AdminDashboardPage() {
    return (
        <div className="space-y-6">
            <section>
                <h1 className="text-h1 text-text-primary">Admin Dashboard</h1>
                <p className="mt-1 text-body-sm text-text-secondary">
                    Manage users, company approvals, rules and system-wide operations.
                </p>
            </section>

            <div className="grid grid-cols-3 gap-6">
                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">User Management</h2>
                    <p className="mt-2 text-body text-text-secondary">
                        Create, edit, disable or inspect platform users.
                    </p>
                </div>

                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Company Approvals</h2>
                    <p className="mt-2 text-body text-text-secondary">
                        Approve or reject company registrations here.
                    </p>
                </div>

                <div className="rounded-card border border-border bg-card p-card-padding shadow-card">
                    <h2 className="text-h3 text-text-primary">Audit Logs</h2>
                    <p className="mt-2 text-body text-text-secondary">
                        Review important system actions and traceability logs.
                    </p>
                </div>
            </div>
        </div>
    );
}