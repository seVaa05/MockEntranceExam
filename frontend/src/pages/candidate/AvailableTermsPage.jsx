import {useEffect, useMemo, useState} from "react";
import ListControls from "../../components/ListControls";
import {getTerms} from "../../services/termService";
import {formatEnumLabel} from "../../utils/displayFormatters";
import {useSortedPagination} from "../../utils/useSortedPagination";

function AvailableTermsPage() {
    const [terms, setTerms] = useState([]);
    const [error, setError] = useState("");
    const [isLoading, setIsLoading] = useState(true);
    const termSortOptions = useMemo(() => [
        {value: "startsAt", label: "Date", getValue: (term) => new Date(term.startsAt).getTime()},
        {value: "exam", label: "Exam", getValue: (term) => formatEnumLabel(term.exam, "Exam not available")},
        {value: "address", label: "Address", getValue: (term) => term.address},
        {value: "price", label: "Price", getValue: (term) => Number(term.price)},
    ], []);
    const termPagination = useSortedPagination(terms, termSortOptions, "startsAt", "asc");

    useEffect(() => {
        async function loadTerms() {
            try {
                setTerms(await getTerms());
            } catch {
                setError("Available terms could not be loaded.");
            } finally {
                setIsLoading(false);
            }
        }

        loadTerms();
    }, []);

    return (
        <section className="content-panel">
            <h2>Available Terms</h2>
            {isLoading && <p>Loading terms...</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && terms.length === 0 && <p>No terms are currently available.</p>}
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
                {termPagination.paginatedItems.map((term) => (
                    <article className="list-item" key={term.id}>
                        <strong>{formatEnumLabel(term.exam, "Exam not available")}</strong>
                        <span>{new Date(term.startsAt).toLocaleString()}</span>
                        <span>{term.address}</span>
                        <span>Price: {term.price}</span>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default AvailableTermsPage;
