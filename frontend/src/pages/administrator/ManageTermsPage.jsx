import {useEffect, useState} from "react";
import {getTerms} from "../../services/termService";

function ManageTermsPage() {
    const [terms, setTerms] = useState([]);
    const [error, setError] = useState("");
    const [isLoading, setIsLoading] = useState(true);

    useEffect(() => {
        async function loadTerms() {
            try {
                setTerms(await getTerms());
            } catch {
                setError("Terms could not be loaded.");
            } finally {
                setIsLoading(false);
            }
        }

        loadTerms();
    }, []);

    return (
        <section className="content-panel">
            <h2>Manage Terms</h2>
            {isLoading && <p>Loading terms...</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && terms.length === 0 && <p>No terms found.</p>}
            <div className="list-stack">
                {terms.map((term) => (
                    <article className="list-item" key={term.id}>
                        <strong>{term.exam}</strong>
                        <span>{new Date(term.startsAt).toLocaleString()}</span>
                        <span>{term.address}</span>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default ManageTermsPage;
