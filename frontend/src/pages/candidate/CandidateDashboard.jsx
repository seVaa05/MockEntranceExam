import {Link} from "react-router-dom";

function CandidateDashboard() {
    return (
        <section className="dashboard-grid">
            <article className="dashboard-card">
                <h2>Available Terms</h2>
                <p>View open entrance exam terms and choose the one that fits your schedule.</p>
                <Link className="card-action" to="/candidate/terms">View Terms</Link>
            </article>

            <article className="dashboard-card">
                <h2>Create Registration</h2>
                <p>Start a new entrance exam application and submit selected exam terms.</p>
                <Link className="card-action" to="/candidate/registrations/new">Create Registration</Link>
            </article>

            <article className="dashboard-card">
                <h2>My Registrations</h2>
                <p>Track your submitted applications, status, payment deadline, and selected terms.</p>
                <Link className="card-action" to="/candidate/registrations">View Registrations</Link>
            </article>
        </section>
    )
}

export default CandidateDashboard
