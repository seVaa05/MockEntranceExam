import {useEffect, useMemo, useState} from "react";
import {useAuth} from "../../context/useAuth";
import {createRegistration, getMyRegistrations} from "../../services/registrationService";
import {createRegistrationItem, getRegistrationItems} from "../../services/registrationItemService";
import {getTerms} from "../../services/termService";
import {formatEnumLabel} from "../../utils/displayFormatters";
import {sortItems} from "../../utils/useSortedPagination";

const termSortOptions = [
    {value: "startsAt", label: "Date", getValue: (term) => new Date(term.startsAt).getTime()},
];

function addOneMonth(date) {
    const nextMonth = new Date(date);
    nextMonth.setMonth(nextMonth.getMonth() + 1);
    return nextMonth;
}

function hasDuplicateSelectedTerm(items) {
    const selectedTermIds = items.map((item) => item.termId).filter(Boolean);
    return new Set(selectedTermIds).size !== selectedTermIds.length;
}

function getDuplicateRegistrationErrorMessage(requestError) {
    const responseMessage = requestError.response?.data?.message || "";

    if (requestError.response?.status === 409 || responseMessage.includes("already registered for term")) {
        return "You are already registered for one of the selected exam terms.";
    }

    return responseMessage || "Registration could not be created.";
}

function CreateRegistrationPage() {
    const {user} = useAuth();
    const [terms, setTerms] = useState([]);
    const [registeredTermIds, setRegisteredTermIds] = useState(new Set());
    const [items, setItems] = useState([{termId: "", price: ""}]);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [isLoadingTerms, setIsLoadingTerms] = useState(true);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [registrationPreview, setRegistrationPreview] = useState(null);
    const sortedTerms = useMemo(() => (
        sortItems(terms, termSortOptions, "startsAt", "asc")
    ), [terms]);

    useEffect(() => {
        async function loadTerms() {
            try {
                const [loadedTerms, loadedRegistrations] = await Promise.all([
                    getTerms(),
                    getMyRegistrations(),
                ]);
                const activeRegistrations = loadedRegistrations.filter((registration) => registration.active !== false);
                const activeRegistrationItems = await Promise.all(
                    activeRegistrations.map((registration) => getRegistrationItems(registration.id))
                );

                setTerms(loadedTerms);
                setRegisteredTermIds(new Set(activeRegistrationItems.flat().map((item) => String(item.termId))));
            } catch {
                setError("Available terms could not be loaded.");
            } finally {
                setIsLoadingTerms(false);
            }
        }

        loadTerms();
    }, []);

    function updateItem(index, field, value) {
        setItems((currentItems) => currentItems.map((item, itemIndex) => (
            itemIndex === index ? {...item, [field]: value} : item
        )));
    }

    function getTermPrice(selectedTermId) {
        const selectedTerm = sortedTerms.find((term) => String(term.id) === String(selectedTermId));
        return selectedTerm?.price ?? "";
    }

    function updateSelectedTerm(index, selectedTermId) {
        setItems((currentItems) => currentItems.map((item, itemIndex) => (
            itemIndex === index
                ? {...item, termId: selectedTermId, price: getTermPrice(selectedTermId)}
                : item
        )));
    }

    function addItem() {
        setItems((currentItems) => [...currentItems, {termId: "", price: ""}]);
    }

    function removeItem(index) {
        setItems((currentItems) => {
            if (currentItems.length === 1) {
                return currentItems;
            }

            return currentItems.filter((_, itemIndex) => itemIndex !== index);
        });
    }

    function buildRegistrationPreview() {
        const createdAt = new Date();
        const cancellationDate = addOneMonth(createdAt);
        const totalCost = items.reduce((sum, item) => sum + Number(item.price), 0);
        const previewItems = items.map((item, index) => ({
            ...item,
            serialNumber: index + 1,
            term: sortedTerms.find((term) => String(term.id) === String(item.termId)),
        }));

        return {
            createdAt,
            cancellationDate,
            totalCost,
            items: previewItems,
        };
    }

    function handleSubmit(event) {
        event.preventDefault();
        setMessage("");
        setError("");

        if (items.some((item) => !item.termId)) {
            setError("Please select an exam term for every item.");
            return;
        }

        if (items.some((item) => !item.price || Number(item.price) < 0)) {
            setError("Please enter a valid price for every item.");
            return;
        }

        if (hasDuplicateSelectedTerm(items)) {
            setError("You cannot select the same exam term more than once.");
            return;
        }

        if (items.some((item) => registeredTermIds.has(String(item.termId)))) {
            setError("You are already registered for one of the selected exam terms.");
            return;
        }

        setRegistrationPreview(buildRegistrationPreview());
    }

    async function confirmCreateRegistration() {
        if (!registrationPreview) {
            return;
        }

        setIsSubmitting(true);
        setError("");

        try {
            const registration = await createRegistration({
                candidateId: user.id,
                createdAt: registrationPreview.createdAt.toISOString(),
                totalCost: registrationPreview.totalCost,
                status: "WAITING_FOR_PAYMENT",
                cancellationDate: registrationPreview.cancellationDate.toISOString(),
            });

            await Promise.all(registrationPreview.items.map((item) => createRegistrationItem({
                registrationId: registration.id,
                termId: Number(item.termId),
                price: Number(item.price),
                serialNumber: item.serialNumber,
            })));

            setMessage("Registration was created successfully.");
            setItems([{termId: "", price: ""}]);
            setRegisteredTermIds((currentTermIds) => {
                const nextTermIds = new Set(currentTermIds);
                registrationPreview.items.forEach((item) => nextTermIds.add(String(item.termId)));
                return nextTermIds;
            });
            setRegistrationPreview(null);
        } catch (requestError) {
            setError(getDuplicateRegistrationErrorMessage(requestError));
        } finally {
            setIsSubmitting(false);
        }
    }

    return (
        <section className="content-panel">
            <h2>Create Registration</h2>
            <p>Select an exam term and enter registration item details.</p>

            <form className="registration-form" onSubmit={handleSubmit}>
                <div className="registration-items">
                    {items.map((item, index) => (
                        <section className="registration-item" key={index}>
                            <div className="registration-item-header">
                                <strong>Item {index + 1}</strong>
                                <button
                                    type="button"
                                    className="remove-item-button"
                                    onClick={() => removeItem(index)}
                                    disabled={items.length === 1}
                                    aria-label={`Remove item ${index + 1}`}
                                >
                                    ×
                                </button>
                            </div>

                            <label>
                                Exam term
                                <select
                                    value={item.termId}
                                    onChange={(event) => updateSelectedTerm(index, event.target.value)}
                                    disabled={isLoadingTerms}
                                >
                                    <option value="">{isLoadingTerms ? "Loading terms..." : "Select term"}</option>
                                    {sortedTerms.map((term) => (
                                        <option key={term.id} value={term.id}>
                                            {formatEnumLabel(term.exam, "Exam not available")} - {new Date(term.startsAt).toLocaleString()} - {term.address}
                                        </option>
                                    ))}
                                </select>
                            </label>

                            <label>
                                Price
                                <input
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    value={item.price}
                                    onChange={(event) => updateItem(index, "price", event.target.value)}
                                    placeholder="Price is set by selected term"
                                    readOnly
                                />
                            </label>
                        </section>
                    ))}
                </div>

                {message && <p className="panel-success">{message}</p>}
                {error && <p className="panel-error">{error}</p>}

                <div className="form-actions">
                    <button type="button" className="ghost-button" onClick={addItem}>
                        Add Item
                    </button>
                    <button type="submit" disabled={isSubmitting || isLoadingTerms}>
                        {isSubmitting ? "Creating..." : "Create Registration"}
                    </button>
                </div>
            </form>

            {registrationPreview && (
                <div className="modal-backdrop" role="presentation">
                    <section className="confirm-modal registration-preview-modal" role="dialog" aria-modal="true" aria-labelledby="registration-preview-title">
                        <h3 id="registration-preview-title">Review registration</h3>
                        <p>Please review your registration before confirming.</p>

                        <div className="preview-summary">
                            <span>Status: {formatEnumLabel("WAITING_FOR_PAYMENT")}</span>
                            <span>Total cost: {registrationPreview.totalCost}</span>
                            <span>Payment deadline: {registrationPreview.cancellationDate.toLocaleString()}</span>
                        </div>

                        <div className="readonly-items">
                            <strong>Items</strong>
                            {registrationPreview.items.map((item) => (
                                <div className="readonly-item" key={`${item.serialNumber}-${item.termId}`}>
                                    <strong>{item.serialNumber}</strong>
                                    <span>{formatEnumLabel(item.term?.exam, "Exam not available")}</span>
                                    <span>Price: {item.price}</span>
                                    <span>{item.term?.startsAt ? new Date(item.term.startsAt).toLocaleString() : "Date not available"}</span>
                                    <span>{item.term?.address || "Location not available"}</span>
                                </div>
                            ))}
                        </div>

                        {error && <p className="panel-error">{error}</p>}

                        <div className="modal-actions">
                            <button
                                type="button"
                                className="ghost-button"
                                onClick={() => setRegistrationPreview(null)}
                                disabled={isSubmitting}
                            >
                                Cancel
                            </button>
                            <button
                                type="button"
                                onClick={confirmCreateRegistration}
                                disabled={isSubmitting}
                            >
                                {isSubmitting ? "Confirming..." : "Confirm Registration"}
                            </button>
                        </div>
                    </section>
                </div>
            )}
        </section>
    );
}

export default CreateRegistrationPage;
