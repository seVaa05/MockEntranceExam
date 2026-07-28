import {useEffect, useMemo, useState} from "react";
import ListControls from "../../components/ListControls";
import {getRegistrations, updateRegistration} from "../../services/registrationService";
import {getCandidates} from "../../services/candidateService";
import {createPayment} from "../../services/paymentService";
import {useAuth} from "../../context/useAuth";
import {formatEnumLabel, getRegistrationStatusClass} from "../../utils/displayFormatters";
import {useSortedPagination} from "../../utils/useSortedPagination";

function getCandidateFullName(candidate) {
    if (!candidate) {
        return "Candidate not found";
    }

    return [candidate.firstName, candidate.lastName].filter(Boolean).join(" ") || "Name not available";
}

function hasCancellationDatePassed(registration) {
    return registration.cancellationDate && new Date(registration.cancellationDate) < new Date();
}

function canApproveRegistration(registration) {
    return registration.active !== false
        && registration.status !== "PAID"
        && registration.status !== "EXPIRED";
}

function RegistrationsPage() {
    const {user} = useAuth();
    const [registrations, setRegistrations] = useState([]);
    const [candidatesById, setCandidatesById] = useState({});
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [isLoading, setIsLoading] = useState(true);
    const [approvingRegistrationId, setApprovingRegistrationId] = useState(null);
    const registrationSortOptions = useMemo(() => [
        {value: "id", label: "Registration ID", getValue: (registration) => registration.id},
        {value: "candidate", label: "Candidate", getValue: (registration) => getCandidateFullName(candidatesById[registration.candidateId])},
        {value: "status", label: "Status", getValue: (registration) => formatEnumLabel(registration.status)},
        {value: "totalCost", label: "Total cost", getValue: (registration) => Number(registration.totalCost)},
        {value: "cancellationDate", label: "Cancellation date", getValue: (registration) => new Date(registration.cancellationDate).getTime()},
    ], [candidatesById]);
    const registrationPagination = useSortedPagination(registrations, registrationSortOptions, "id", "desc");

    useEffect(() => {
        async function loadRegistrations() {
            try {
                const [loadedRegistrations, loadedCandidates] = await Promise.all([
                    getRegistrations(),
                    getCandidates(),
                ]);

                setRegistrations(loadedRegistrations);
                setCandidatesById(Object.fromEntries(loadedCandidates.map((candidate) => [candidate.id, candidate])));
            } catch {
                setError("Registrations could not be loaded.");
            } finally {
                setIsLoading(false);
            }
        }

        loadRegistrations();
    }, []);

    async function approveRegistration(registration) {
        setError("");
        setMessage("");
        setApprovingRegistrationId(registration.id);

        const registrationIsExpired = hasCancellationDatePassed(registration);
        const nextStatus = registrationIsExpired ? "EXPIRED" : "PAID";
        const nextRegistration = {
            ...registration,
            status: nextStatus,
            active: !registrationIsExpired,
        };

        try {
            if (!registrationIsExpired) {
                await createPayment({
                    registrationId: registration.id,
                    administratorId: user.id,
                    amount: registration.totalCost,
                    deadline: registration.cancellationDate,
                    recordedAt: new Date().toISOString(),
                });
            }

            const savedRegistration = await updateRegistration(registration.id, nextRegistration);

            setRegistrations((currentRegistrations) => currentRegistrations.map((currentRegistration) => (
                currentRegistration.id === registration.id ? savedRegistration : currentRegistration
            )));
            setMessage(registrationIsExpired
                ? "Registration has expired because its cancellation date has passed."
                : "Payment was created and registration was marked as paid."
            );
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Registration could not be approved.");
        } finally {
            setApprovingRegistrationId(null);
        }
    }

    return (
        <section className="content-panel">
            <h2>Registrations</h2>
            {isLoading && <p>Loading registrations...</p>}
            {message && <p className="panel-success">{message}</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && registrations.length === 0 && <p>No registrations found.</p>}
            {!isLoading && !error && registrations.length > 0 && (
                <ListControls
                    sortOptions={registrationSortOptions}
                    sortKey={registrationPagination.sortKey}
                    sortDirection={registrationPagination.sortDirection}
                    pageSize={registrationPagination.pageSize}
                    currentPage={registrationPagination.currentPage}
                    pageCount={registrationPagination.pageCount}
                    totalItems={registrationPagination.totalItems}
                    firstItemIndex={registrationPagination.firstItemIndex}
                    lastItemIndex={registrationPagination.lastItemIndex}
                    onSortKeyChange={registrationPagination.setSortKey}
                    onSortDirectionChange={registrationPagination.setSortDirection}
                    onPageSizeChange={registrationPagination.setPageSize}
                    onPreviousPage={registrationPagination.previousPage}
                    onNextPage={registrationPagination.nextPage}
                />
            )}
            <div className="list-stack registrations-list">
                {registrationPagination.paginatedItems.map((registration) => {
                    const candidate = candidatesById[registration.candidateId];

                    return (
                    <article
                        className={`list-item registration-card ${getRegistrationStatusClass(registration.status)} ${registration.active === false ? "inactive-registration" : ""}`}
                        key={registration.id}
                    >
                        <div className="registration-card-header">
                            <div>
                                <strong>Registration #{registration.id}</strong>
                                <span>Candidate ID: {registration.candidateId}</span>
                                <span>Full name: {getCandidateFullName(candidate)}</span>
                                <span>Status: {formatEnumLabel(registration.status)}</span>
                                <span>Total cost: {registration.totalCost}</span>
                                <span>Cancellation date: {registration.cancellationDate ? new Date(registration.cancellationDate).toLocaleString() : "Date not available"}</span>
                            </div>

                            {canApproveRegistration(registration) && (
                                <button
                                    type="button"
                                    className="approve-registration-button"
                                    onClick={() => approveRegistration(registration)}
                                    disabled={approvingRegistrationId === registration.id}
                                >
                                    {approvingRegistrationId === registration.id ? "Approving..." : "Approve"}
                                </button>
                            )}
                        </div>
                    </article>
                    );
                })}
            </div>
        </section>
    );
}

export default RegistrationsPage;
