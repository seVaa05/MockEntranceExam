import {useCallback, useEffect, useMemo, useState} from "react";
import ListControls from "../../components/ListControls";
import {cancelRegistration, getMyRegistrations} from "../../services/registrationService";
import {getRegistrationItems} from "../../services/registrationItemService";
import {getTerms} from "../../services/termService";
import {simulateSuccessfulPayment} from "../../services/paymentService";
import {formatEnumLabel, getRegistrationStatusClass} from "../../utils/displayFormatters";
import {useSortedPagination} from "../../utils/useSortedPagination";

function formatDateTime(value) {
    return value ? new Date(value).toLocaleString() : "Date not available";
}

function formatStatus(status) {
    return formatEnumLabel(status);
}

function getInitialPaymentMessage() {
    const params = new URLSearchParams(window.location.search);
    return params.get("paypalCancelled") ? "PayPal Sandbox payment was cancelled." : "";
}

function MyRegistrationsPage() {
    const [registrations, setRegistrations] = useState([]);
    const [termsById, setTermsById] = useState({});
    const [error, setError] = useState("");
    const [message, setMessage] = useState(getInitialPaymentMessage);
    const [isLoading, setIsLoading] = useState(true);
    const [registrationToCancel, setRegistrationToCancel] = useState(null);
    const [isCancelling, setIsCancelling] = useState(false);
    const [payingRegistrationId, setPayingRegistrationId] = useState(null);
    const registrationSortOptions = useMemo(() => [
        {value: "id", label: "Registration ID", getValue: (registration) => registration.id},
        {value: "status", label: "Status", getValue: (registration) => formatStatus(registration.status)},
        {value: "totalCost", label: "Total cost", getValue: (registration) => Number(registration.totalCost)},
        {value: "itemCount", label: "Item count", getValue: (registration) => registration.items?.length || 0},
    ], []);
    const registrationPagination = useSortedPagination(registrations, registrationSortOptions, "id", "desc");

    function canCancelRegistration(registration) {
        return registration.active !== false
            && registration.status !== "PAID"
            && registration.status !== "EXPIRED";
    }

    function canPayWithPayPal(registration) {
        return registration.active !== false
            && registration.status === "WAITING_FOR_PAYMENT";
    }

    const loadRegistrationData = useCallback(async () => {
        const [loadedRegistrations, loadedTerms] = await Promise.all([
            getMyRegistrations(),
            getTerms(),
        ]);
        const loadedTermsById = Object.fromEntries(loadedTerms.map((term) => [term.id, term]));
        const registrationsWithItems = await Promise.all(loadedRegistrations.map(async (registration) => ({
            ...registration,
            items: await getRegistrationItems(registration.id),
        })));

        setTermsById(loadedTermsById);
        setRegistrations(registrationsWithItems);
    }, []);

    async function confirmCancelRegistration() {
        if (!registrationToCancel) {
            return;
        }

        setIsCancelling(true);
        setError("");
        setMessage("");

        try {
            await cancelRegistration(registrationToCancel.id);
            setRegistrations((currentRegistrations) => currentRegistrations.map((registration) => (
                registration.id === registrationToCancel.id
                    ? {...registration, active: false, status: "CANCELLED"}
                    : registration
            )));
            setRegistrationToCancel(null);
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Registration could not be cancelled.");
        } finally {
            setIsCancelling(false);
        }
    }

    async function startPayPalPayment(registration) {
        setPayingRegistrationId(registration.id);
        setError("");
        setMessage("");

        try {
            await simulateSuccessfulPayment(registration.id);
            await loadRegistrationData();
            setMessage("Payment completed successfully. Confirmation email has been scheduled.");
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Payment could not be completed.");
        } finally {
            setPayingRegistrationId(null);
        }
    }

    useEffect(() => {
        async function loadRegistrations() {
            try {
                await loadRegistrationData();
            } catch {
                setError("Registrations could not be loaded.");
            } finally {
                setIsLoading(false);
            }
        }

        loadRegistrations();
    }, [loadRegistrationData]);

    return (
        <section className="content-panel">
            <h2>My Registrations</h2>
            {isLoading && <p>Loading registrations...</p>}
            {message && <p className="panel-success">{message}</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && registrations.length === 0 && <p>You do not have registrations yet.</p>}
            {!isLoading && !error && registrations.length > 0 && (
                <ListControls
                    sortOptions={registrationSortOptions}
                    pagination={registrationPagination}
                />
            )}
            <div className="list-stack registrations-list">
                {registrationPagination.paginatedItems.map((registration) => (
                    <article
                        className={`list-item registration-card ${getRegistrationStatusClass(registration.status)} ${registration.active === false ? "inactive-registration" : ""}`}
                        key={registration.id}
                    >
                        <div className="registration-card-header">
                            <div>
                                <strong>Registration #{registration.id}</strong>
                                <span>Status: {formatStatus(registration.status)}</span>
                                <span>Total cost: {registration.totalCost}</span>
                            </div>

                            <div className="registration-actions">
                                {canPayWithPayPal(registration) && (
                                    <button
                                        type="button"
                                        className="paypal-payment-button"
                                        onClick={() => startPayPalPayment(registration)}
                                        disabled={payingRegistrationId === registration.id}
                                    >
                                        {payingRegistrationId === registration.id ? "Processing..." : "Pay with PayPal Sandbox"}
                                    </button>
                                )}

                                {canCancelRegistration(registration) && (
                                    <button
                                        type="button"
                                        className="cancel-registration-button"
                                        onClick={() => setRegistrationToCancel(registration)}
                                    >
                                        Cancel Registration
                                    </button>
                                )}
                            </div>
                        </div>

                        <div className="readonly-items">
                            <strong>Items</strong>
                            {registration.items.length === 0 && <span>No items found for this registration.</span>}
                            {registration.items.map((item, index) => {
                                const term = termsById[item.termId];

                                return (
                                <div className="readonly-item" key={`${item.registrationId}-${item.termId}`}>
                                    <strong>{index + 1}</strong>
                                    <span>{formatEnumLabel(term?.exam, "Exam not available")}</span>
                                    <span>Price: {item.price}</span>
                                    <span>{formatDateTime(term?.startsAt)}</span>
                                    <span>{term?.address || "Location not available"}</span>
                                </div>
                                );
                            })}
                        </div>
                    </article>
                ))}
            </div>

            {registrationToCancel && (
                <div className="modal-backdrop" role="presentation">
                    <section className="confirm-modal" role="dialog" aria-modal="true" aria-labelledby="cancel-title">
                        <h3 id="cancel-title">Cancel registration?</h3>
                        <p>
                            Registration #{registrationToCancel.id} will be cancelled and marked as inactive.
                            You will still be able to view it as read-only.
                        </p>

                        <div className="modal-actions">
                            <button
                                type="button"
                                className="ghost-button"
                                onClick={() => setRegistrationToCancel(null)}
                                disabled={isCancelling}
                            >
                                Keep Registration
                            </button>
                            <button
                                type="button"
                                className="danger-button"
                                onClick={confirmCancelRegistration}
                                disabled={isCancelling}
                            >
                                {isCancelling ? "Cancelling..." : "Yes, Cancel"}
                            </button>
                        </div>
                    </section>
                </div>
            )}
        </section>
    );
}

export default MyRegistrationsPage;
