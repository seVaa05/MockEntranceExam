import {useState} from "react";
import {useAuth} from "../../context/useAuth";
import {createRegistration} from "../../services/registrationService";

function CreateRegistrationPage() {
    const {user} = useAuth();
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [isSubmitting, setIsSubmitting] = useState(false);

    async function handleCreateRegistration() {
        setMessage("");
        setError("");
        setIsSubmitting(true);

        try {
            const registration = await createRegistration({
                candidateId: user.id,
                createdAt: new Date().toISOString(),
                totalCost: 0,
                status: "WAITING_FOR_PAYMENT",
                cancellationDate: null,
            });

            setMessage(`Registration #${registration.id} was created.`);
        } catch {
            setError("Registration could not be created.");
        } finally {
            setIsSubmitting(false);
        }
    }

    return (
        <section className="content-panel">
            <h2>Create Registration</h2>
            <p>Create a new entrance exam registration for your candidate account.</p>
            {message && <p className="panel-success">{message}</p>}
            {error && <p className="panel-error">{error}</p>}
            <button type="button" onClick={handleCreateRegistration} disabled={isSubmitting}>
                {isSubmitting ? "Creating..." : "Create Registration"}
            </button>
        </section>
    );
}

export default CreateRegistrationPage;
