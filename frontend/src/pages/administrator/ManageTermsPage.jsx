import {useEffect, useState} from "react";
import {createTerm, deleteTerm, getTerms, updateTerm} from "../../services/termService";
import {useAuth} from "../../context/useAuth.js";

const emptyForm = {
    startsAt: "",
    address: "",
    exam: "MATH",
    price: "",
};

function toDateTimeInputValue(value) {
    if (!value) {
        return "";
    }

    const date = new Date(value);
    date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
    return date.toISOString().slice(0, 16);
}

function ManageTermsPage() {
    const {user} = useAuth();
    const [terms, setTerms] = useState([]);
    const [termForm, setTermForm] = useState(emptyForm);
    const [editingTerm, setEditingTerm] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [isLoading, setIsLoading] = useState(true);
    const [isSaving, setIsSaving] = useState(false);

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

    function openCreateModal() {
        setEditingTerm(null);
        setTermForm(emptyForm);
        setError("");
        setMessage("");
        setIsModalOpen(true);
    }

    function openUpdateModal(term) {
        setEditingTerm(term);
        setTermForm({
            startsAt: toDateTimeInputValue(term.startsAt),
            address: term.address,
            exam: term.exam,
            price: String(term.price),
        });
        setError("");
        setMessage("");
        setIsModalOpen(true);
    }

    function updateForm(field, value) {
        setTermForm((currentForm) => ({...currentForm, [field]: value}));
    }

    async function handleSaveTerm(event) {
        event.preventDefault();
        setError("");
        setMessage("");

        if (!termForm.startsAt || !termForm.address.trim() || !termForm.price) {
            setError("Please fill in all term fields.");
            return;
        }

        setIsSaving(true);

        try {
            const payload = {
                administratorId: user.id,
                startsAt: new Date(termForm.startsAt).toISOString(),
                address: termForm.address,
                exam: termForm.exam,
                price: Number(termForm.price),
            };

            const savedTerm = editingTerm
                ? await updateTerm(editingTerm.id, payload)
                : await createTerm(payload);

            setTerms((currentTerms) => editingTerm
                ? currentTerms.map((term) => term.id === savedTerm.id ? savedTerm : term)
                : [...currentTerms, savedTerm]
            );
            setMessage(editingTerm ? "Term was updated." : "Term was created.");
            setIsModalOpen(false);
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Term could not be saved.");
        } finally {
            setIsSaving(false);
        }
    }

    async function handleDeleteTerm(termId) {
        const confirmed = window.confirm("Are you sure you want to delete this term?");

        if (!confirmed) {
            return;
        }

        try {
            await deleteTerm(termId);
            setTerms((currentTerms) => currentTerms.filter((term) => term.id !== termId));
            setMessage("Term was deleted.");
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Term could not be deleted.");
        }
    }

    return (
        <section className="content-panel">
            <div className="section-header">
                <h2>Manage Terms</h2>
                <button type="button" onClick={openCreateModal}>Create Term</button>
            </div>
            {isLoading && <p>Loading terms...</p>}
            {message && <p className="panel-success">{message}</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && terms.length === 0 && <p>No terms found.</p>}
            <div className="list-stack">
                {terms.map((term) => (
                    <article className="list-item term-list-item" key={term.id}>
                        <div>
                            <strong>{term.exam}</strong>
                            <span>{new Date(term.startsAt).toLocaleString()}</span>
                            <span>{term.address}</span>
                            <span>Price: {term.price}</span>
                        </div>

                        <div className="term-actions">
                            <button type="button" className="ghost-button" onClick={() => openUpdateModal(term)}>
                                Update
                            </button>
                            <button type="button" className="danger-button" onClick={() => handleDeleteTerm(term.id)}>
                                Delete
                            </button>
                        </div>
                    </article>
                ))}
            </div>

            {isModalOpen && (
                <div className="modal-backdrop" role="presentation">
                    <section className="confirm-modal registration-preview-modal" role="dialog" aria-modal="true" aria-labelledby="term-form-title">
                        <h3 id="term-form-title">{editingTerm ? "Update term" : "Create term"}</h3>

                        <form className="registration-form" onSubmit={handleSaveTerm}>
                            <label>
                                Exam
                                <select value={termForm.exam} onChange={(event) => updateForm("exam", event.target.value)}>
                                    <option value="MATH">Math</option>
                                    <option value="GENERAL_KNOWLEDGE">General knowledge</option>
                                </select>
                            </label>

                            <label>
                                Starts at
                                <input
                                    type="datetime-local"
                                    value={termForm.startsAt}
                                    onChange={(event) => updateForm("startsAt", event.target.value)}
                                />
                            </label>

                            <label>
                                Address
                                <input
                                    value={termForm.address}
                                    onChange={(event) => updateForm("address", event.target.value)}
                                    placeholder="Enter address"
                                />
                            </label>

                            <label>
                                Price
                                <input
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    value={termForm.price}
                                    onChange={(event) => updateForm("price", event.target.value)}
                                    placeholder="Enter price"
                                />
                            </label>

                            <div className="modal-actions">
                                <button
                                    type="button"
                                    className="ghost-button"
                                    onClick={() => setIsModalOpen(false)}
                                    disabled={isSaving}
                                >
                                    Cancel
                                </button>
                                <button type="submit" disabled={isSaving}>
                                    {isSaving ? "Saving..." : "Save Term"}
                                </button>
                            </div>
                        </form>
                    </section>
                </div>
            )}
        </section>
    );
}

export default ManageTermsPage;
