import {useEffect, useState} from "react";
import {getPayments} from "../../services/paymentService";

function PaymentsPage() {
    const [payments, setPayments] = useState([]);
    const [error, setError] = useState("");
    const [isLoading, setIsLoading] = useState(true);

    useEffect(() => {
        async function loadPayments() {
            try {
                setPayments(await getPayments());
            } catch {
                setError("Payments could not be loaded.");
            } finally {
                setIsLoading(false);
            }
        }

        loadPayments();
    }, []);

    return (
        <section className="content-panel">
            <h2>Payments</h2>
            {isLoading && <p>Loading payments...</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && payments.length === 0 && <p>No payments found.</p>}
            <div className="list-stack">
                {payments.map((payment) => (
                    <article className="list-item" key={payment.id}>
                        <strong>Payment #{payment.id}</strong>
                        <span>Registration ID: {payment.registrationId}</span>
                        <span>Amount: {payment.amount}</span>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default PaymentsPage;
