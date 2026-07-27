import {useEffect, useState} from "react";
import {useAuth} from "../../context/useAuth";
import {createRegistration} from "../../services/registrationService";
import {createRegistrationItem} from "../../services/registrationItemService";
import {getTerms} from "../../services/termService";

function addOneMonth(date) {
    const nextMonth = new Date(date);
    nextMonth.setMonth(nextMonth.getMonth() + 1);
    return nextMonth;
}

function CreateRegistrationPage() {
    const {user} = useAuth();
    const [terms, setTerms] = useState([]);
    const [items, setItems] = useState([{termId: "", price: ""}]);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [isLoadingTerms, setIsLoadingTerms] = useState(true);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [registrationPreview, setRegistrationPreview] = useState(null);

    useEffect(() => {
        async function loadTerms() {
            try {
                setTerms(await getTerms());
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
        const selectedTerm = terms.find((term) => String(term.id) === String(selectedTermId));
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
            term: terms.find((term) => String(term.id) === String(item.termId)),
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
            setRegistrationPreview(null);
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Registration could not be created.");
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
                                    {terms.map((term) => (
                                        <option key={term.id} value={term.id}>
                                            {term.exam} - {new Date(term.startsAt).toLocaleString()} - {term.address}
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
                            <span>Status: WAITING FOR PAYMENT</span>
                            <span>Total cost: {registrationPreview.totalCost}</span>
                            <span>Payment deadline: {registrationPreview.cancellationDate.toLocaleString()}</span>
                        </div>

                        <div className="readonly-items">
                            <strong>Items</strong>
                            {registrationPreview.items.map((item) => (
                                <div className="readonly-item" key={`${item.serialNumber}-${item.termId}`}>
                                    <strong>{item.serialNumber}</strong>
                                    <span>{item.term?.exam || "Exam not available"}</span>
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
