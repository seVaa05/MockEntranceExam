import {useEffect, useState} from "react";
import {getRegistrations} from "../../services/registrationService";

function RegistrationsPage() {
    const [registrations, setRegistrations] = useState([]);
    const [error, setError] = useState("");
    const [isLoading, setIsLoading] = useState(true);

    useEffect(() => {
        async function loadRegistrations() {
            try {
                setRegistrations(await getRegistrations());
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
            <h2>Registrations</h2>
            {isLoading && <p>Loading registrations...</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && registrations.length === 0 && <p>No registrations found.</p>}
            <div className="list-stack">
                {registrations.map((registration) => (
                    <article className="list-item" key={registration.id}>
                        <strong>Registration #{registration.id}</strong>
                        <span>Candidate ID: {registration.candidateId}</span>
                        <span>Status: {registration.status}</span>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default RegistrationsPage;
