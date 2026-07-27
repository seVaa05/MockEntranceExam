import {useEffect, useState} from "react";
import {getMyRegistrations} from "../../services/registrationService";

function MyRegistrationsPage() {
    const [registrations, setRegistrations] = useState([]);
    const [error, setError] = useState("");
    const [isLoading, setIsLoading] = useState(true);

    useEffect(() => {
        async function loadRegistrations() {
            try {
                setRegistrations(await getMyRegistrations());
            } catch {
                setError("Registrations could not be loaded.");
            } finally {
                setIsLoading(false);
            }
        }

        loadRegistrations();
    }, []);

    return (
        <section className="content-panel">
            <h2>My Registrations</h2>
            {isLoading && <p>Loading registrations...</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && registrations.length === 0 && <p>You do not have registrations yet.</p>}
            <div className="list-stack">
                {registrations.map((registration) => (
                    <article className="list-item" key={registration.id}>
                        <strong>Registration #{registration.id}</strong>
                        <span>Status: {registration.status}</span>
                        <span>Total cost: {registration.totalCost}</span>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default MyRegistrationsPage;
