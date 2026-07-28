import {Link} from "react-router-dom";

function AdministratorDashboard() {
    return (
        <section className="dashboard-grid">
            <article className="dashboard-card">
                <h2>Manage Terms</h2>
                <p>Create, update, and remove entrance exam terms available to candidates.</p>
                <Link className="card-action" to="/admin/terms">Manage Terms</Link>
            </article>

            <article className="dashboard-card">
                <h2>Registrations</h2>
                <p>Review candidate applications and update their registration status.</p>
                <Link className="card-action" to="/admin/registrations">View Registrations</Link>
            </article>

            <article className="dashboard-card">
                <h2>Payments</h2>
                <p>Record payments and monitor application payment deadlines.</p>
                <Link className="card-action" to="/admin/payments">Manage Payments</Link>
            </article>

            <article className="dashboard-card">
                <h2>New Administrator</h2>
                <p>Create another administrator account with access to system management tools.</p>
                <Link className="card-action" to="/admin/administrators/new">Register Administrator</Link>
            </article>
        </section>
    )
}

export default AdministratorDashboard
