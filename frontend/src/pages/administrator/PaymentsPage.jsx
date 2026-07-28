import {useEffect, useMemo, useState} from "react";
import ListControls from "../../components/ListControls";
import {getPayments} from "../../services/paymentService";
import {getRegistrations} from "../../services/registrationService";
import {getAdministrators} from "../../services/administratorService";
import {useSortedPagination} from "../../utils/useSortedPagination";

function getFullName(user) {
    if (!user) {
        return "Administrator not found";
    }

    return [user.firstName, user.lastName].filter(Boolean).join(" ") || "Name not available";
}

function PaymentsPage() {
    const [payments, setPayments] = useState([]);
    const [registrationsById, setRegistrationsById] = useState({});
    const [administratorsById, setAdministratorsById] = useState({});
    const [error, setError] = useState("");
    const [isLoading, setIsLoading] = useState(true);
    const paymentSortOptions = useMemo(() => [
        {value: "id", label: "Payment ID", getValue: (payment) => payment.id},
        {value: "registrationId", label: "Registration ID", getValue: (payment) => payment.registrationId},
        {value: "candidateId", label: "Candidate ID", getValue: (payment) => registrationsById[payment.registrationId]?.candidateId || 0},
        {value: "administrator", label: "Administrator", getValue: (payment) => getFullName(administratorsById[payment.administratorId])},
        {value: "amount", label: "Amount", getValue: (payment) => Number(payment.amount)},
        {value: "recordedAt", label: "Recorded at", getValue: (payment) => new Date(payment.recordedAt).getTime()},
    ], [administratorsById, registrationsById]);
    const paymentPagination = useSortedPagination(payments, paymentSortOptions, "id", "desc");

    useEffect(() => {
        async function loadPayments() {
            try {
                const [loadedPayments, loadedRegistrations, loadedAdministrators] = await Promise.all([
                    getPayments(),
                    getRegistrations(),
                    getAdministrators(),
                ]);

                setPayments(loadedPayments);
                setRegistrationsById(Object.fromEntries(loadedRegistrations.map((registration) => [registration.id, registration])));
                setAdministratorsById(Object.fromEntries(loadedAdministrators.map((administrator) => [administrator.id, administrator])));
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
            {!isLoading && !error && payments.length > 0 && (
                <ListControls
                    sortOptions={paymentSortOptions}
                    sortKey={paymentPagination.sortKey}
                    sortDirection={paymentPagination.sortDirection}
                    pageSize={paymentPagination.pageSize}
                    currentPage={paymentPagination.currentPage}
                    pageCount={paymentPagination.pageCount}
                    totalItems={paymentPagination.totalItems}
                    firstItemIndex={paymentPagination.firstItemIndex}
                    lastItemIndex={paymentPagination.lastItemIndex}
                    onSortKeyChange={paymentPagination.setSortKey}
                    onSortDirectionChange={paymentPagination.setSortDirection}
                    onPageSizeChange={paymentPagination.setPageSize}
                    onPreviousPage={paymentPagination.previousPage}
                    onNextPage={paymentPagination.nextPage}
                />
            )}
            <div className="list-stack">
                {paymentPagination.paginatedItems.map((payment) => {
                    const registration = registrationsById[payment.registrationId];
                    const administrator = administratorsById[payment.administratorId];

                    return (
                    <article className="list-item" key={payment.id}>
                        <strong>Payment #{payment.id}</strong>
                        <span>Registration ID: {payment.registrationId}</span>
                        <span>Administrator: {getFullName(administrator)}</span>
                        <span>Candidate ID: {registration?.candidateId || "Candidate not found"}</span>
                        <span>Amount: {payment.amount}</span>
                    </article>
                    );
                })}
            </div>
        </section>
    );
}

export default PaymentsPage;
