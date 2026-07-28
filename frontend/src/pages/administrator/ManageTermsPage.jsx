import {useEffect, useMemo, useState} from "react";
import ListControls from "../../components/ListControls";
import {createTerm, deleteTerm, downloadTermCandidatesPdf, getTerms, updateTerm} from "../../services/termService";
import {getRegistrations} from "../../services/registrationService";
import {getRegistrationItems} from "../../services/registrationItemService";
import {getCandidates} from "../../services/candidateService";
import {useAuth} from "../../context/useAuth.js";
import {formatEnumLabel} from "../../utils/displayFormatters";
import {useSortedPagination} from "../../utils/useSortedPagination";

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

function getCandidateFullName(candidate) {
    if (!candidate) {
        return "Candidate not found";
    }

    return [candidate.firstName, candidate.lastName].filter(Boolean).join(" ") || "Name not available";
}

function ManageTermsPage() {
    const {user} = useAuth();
    const [terms, setTerms] = useState([]);
    const [candidatesByTermId, setCandidatesByTermId] = useState({});
    const [termForm, setTermForm] = useState(emptyForm);
    const [editingTerm, setEditingTerm] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [isLoading, setIsLoading] = useState(true);
    const [isSaving, setIsSaving] = useState(false);
    const [isDownloadingPdf, setIsDownloadingPdf] = useState(false);
    const termSortOptions = useMemo(() => [
        {value: "startsAt", label: "Date", getValue: (term) => new Date(term.startsAt).getTime()},
        {value: "exam", label: "Exam", getValue: (term) => formatEnumLabel(term.exam, "Exam not available")},
        {value: "address", label: "Address", getValue: (term) => term.address},
        {value: "price", label: "Price", getValue: (term) => Number(term.price)},
        {value: "candidateCount", label: "Candidate count", getValue: (term) => candidatesByTermId[term.id]?.length || 0},
    ], [candidatesByTermId]);
    const termPagination = useSortedPagination(terms, termSortOptions, "startsAt", "asc");

    useEffect(() => {
        async function loadTerms() {
            try {
                const [loadedTerms, loadedRegistrations, loadedCandidates] = await Promise.all([
                    getTerms(),
                    getRegistrations(),
                    getCandidates(),
                ]);
                const loadedCandidatesById = Object.fromEntries(loadedCandidates.map((candidate) => [candidate.id, candidate]));
                const registrationsWithItems = await Promise.all(loadedRegistrations.map(async (registration) => ({
                    ...registration,
                    items: await getRegistrationItems(registration.id),
                })));
                const nextCandidatesByTermId = {};

                registrationsWithItems.forEach((registration) => {
                    const candidate = loadedCandidatesById[registration.candidateId];

                    registration.items.forEach((item) => {
                        if (!nextCandidatesByTermId[item.termId]) {
                            nextCandidatesByTermId[item.termId] = [];
                        }

                        nextCandidatesByTermId[item.termId].push({
                            id: registration.candidateId,
                            fullName: getCandidateFullName(candidate),
                            registrationId: registration.id,
                        });
                    });
                });

                setTerms(loadedTerms);
                setCandidatesByTermId(nextCandidatesByTermId);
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

    async function handleDownloadCandidatesPdf() {
        setError("");
        setMessage("");
        setIsDownloadingPdf(true);

        try {
            const pdf = await downloadTermCandidatesPdf();
            const pdfUrl = URL.createObjectURL(pdf);
            const link = document.createElement("a");

            link.href = pdfUrl;
            link.download = "term-candidates.pdf";
            document.body.appendChild(link);
            link.click();
            link.remove();
            URL.revokeObjectURL(pdfUrl);
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Candidate list PDF could not be downloaded.");
        } finally {
            setIsDownloadingPdf(false);
        }
    }

    return (
        <section className="content-panel">
            <div className="section-header">
                <h2>Manage Terms</h2>
                <div className="section-actions">
                    <button
                        type="button"
                        className="ghost-button"
                        onClick={handleDownloadCandidatesPdf}
                        disabled={isDownloadingPdf}
                    >
                        {isDownloadingPdf ? "Preparing PDF..." : "Print Candidate List PDF"}
                    </button>
                    <button type="button" onClick={openCreateModal}>Create Term</button>
                </div>
            </div>
            {isLoading && <p>Loading terms...</p>}
            {message && <p className="panel-success">{message}</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && terms.length === 0 && <p>No terms found.</p>}
            {!isLoading && !error && terms.length > 0 && (
                <ListControls
                    sortOptions={termSortOptions}
                    sortKey={termPagination.sortKey}
                    sortDirection={termPagination.sortDirection}
                    pageSize={termPagination.pageSize}
                    currentPage={termPagination.currentPage}
                    pageCount={termPagination.pageCount}
                    totalItems={termPagination.totalItems}
                    firstItemIndex={termPagination.firstItemIndex}
                    lastItemIndex={termPagination.lastItemIndex}
                    onSortKeyChange={termPagination.setSortKey}
                    onSortDirectionChange={termPagination.setSortDirection}
                    onPageSizeChange={termPagination.setPageSize}
                    onPreviousPage={termPagination.previousPage}
                    onNextPage={termPagination.nextPage}
                />
            )}
            <div className="list-stack">
                {termPagination.paginatedItems.map((term) => {
                    const termCandidates = candidatesByTermId[term.id] || [];

                    return (
                    <article className="list-item term-list-item" key={term.id}>
                        <div>
                            <strong>{formatEnumLabel(term.exam, "Exam not available")}</strong>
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

                        <div className="term-candidates">
                            <strong>Registered candidates</strong>
                            {termCandidates.length === 0 ? (
                                <span>No candidates registered for this term.</span>
                            ) : (
                                <ul>
                                    {termCandidates.map((candidate) => (
                                        <li key={`${term.id}-${candidate.registrationId}-${candidate.id}`}>
                                            <span>{candidate.fullName}</span>
                                            <small>Candidate ID: {candidate.id}</small>
                                            <small>Registration ID: {candidate.registrationId}</small>
                                        </li>
                                    ))}
                                </ul>
                            )}
                        </div>
                    </article>
                    );
                })}
            </div>

            {isModalOpen && (
                <div className="modal-backdrop" role="presentation">
                    <section className="confirm-modal registration-preview-modal" role="dialog" aria-modal="true" aria-labelledby="term-form-title">
                        <div className="modal-header">
                            <h3 id="term-form-title">{editingTerm ? "Update term" : "Create term"}</h3>
                            <button
                                type="button"
                                className="modal-close-button"
                                aria-label="Close term form"
                                onClick={() => setIsModalOpen(false)}
                                disabled={isSaving}
                            >
                                x
                            </button>
                        </div>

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
