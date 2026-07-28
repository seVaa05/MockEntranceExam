import {useEffect, useMemo, useState} from "react";
import ListControls from "../../components/ListControls";
import {getTermCandidateCounts} from "../../services/termService";
import {formatEnumLabel} from "../../utils/displayFormatters";
import {useSortedPagination} from "../../utils/useSortedPagination";

function formatTermLabel(termStatistic) {
    const date = termStatistic.startsAt
        ? new Date(termStatistic.startsAt).toLocaleString()
        : "Date not available";

    return `${formatEnumLabel(termStatistic.exam)} | ${date}`;
}

function TermStatisticsPage() {
    const [termStatistics, setTermStatistics] = useState([]);
    const [error, setError] = useState("");
    const [isLoading, setIsLoading] = useState(true);
    const statisticSortOptions = useMemo(() => [
        {value: "startsAt", label: "Date", getValue: (termStatistic) => new Date(termStatistic.startsAt).getTime()},
        {value: "exam", label: "Exam", getValue: (termStatistic) => formatEnumLabel(termStatistic.exam)},
        {value: "address", label: "Address", getValue: (termStatistic) => termStatistic.address},
        {value: "candidateCount", label: "Candidate count", getValue: (termStatistic) => termStatistic.candidateCount || 0},
    ], []);
    const statisticPagination = useSortedPagination(termStatistics, statisticSortOptions, "candidateCount", "desc");

    useEffect(() => {
        async function loadTermStatistics() {
            try {
                const loadedTermStatistics = await getTermCandidateCounts();
                setTermStatistics(loadedTermStatistics);
            } catch {
                setError("Statistics could not be loaded.");
            } finally {
                setIsLoading(false);
            }
        }

        loadTermStatistics();
    }, []);

    const maxCandidateCount = useMemo(() => (
        Math.max(1, ...statisticPagination.paginatedItems.map((termStatistic) => termStatistic.candidateCount || 0))
    ), [statisticPagination.paginatedItems]);

    const totalCandidates = useMemo(() => (
        termStatistics.reduce((total, termStatistic) => total + (termStatistic.candidateCount || 0), 0)
    ), [termStatistics]);

    return (
        <section className="content-panel">
            <div className="section-header">
                <div>
                    <h2>Term statistics</h2>
                    <p className="section-subtitle">Candidates per term</p>
                </div>
                <strong className="stat-summary">{totalCandidates}</strong>
            </div>

            {isLoading && <p>Loading statistics...</p>}
            {error && <p className="panel-error">{error}</p>}
            {!isLoading && !error && termStatistics.length === 0 && <p>No terms found.</p>}
            {!isLoading && !error && termStatistics.length > 0 && (
                <ListControls
                    sortOptions={statisticSortOptions}
                    sortKey={statisticPagination.sortKey}
                    sortDirection={statisticPagination.sortDirection}
                    pageSize={statisticPagination.pageSize}
                    currentPage={statisticPagination.currentPage}
                    pageCount={statisticPagination.pageCount}
                    totalItems={statisticPagination.totalItems}
                    firstItemIndex={statisticPagination.firstItemIndex}
                    lastItemIndex={statisticPagination.lastItemIndex}
                    onSortKeyChange={statisticPagination.setSortKey}
                    onSortDirectionChange={statisticPagination.setSortDirection}
                    onPageSizeChange={statisticPagination.setPageSize}
                    onPreviousPage={statisticPagination.previousPage}
                    onNextPage={statisticPagination.nextPage}
                />
            )}

            {!isLoading && !error && termStatistics.length > 0 && (
                <div className="term-chart" aria-label="Candidates per term chart">
                    {statisticPagination.paginatedItems.map((termStatistic) => {
                        const candidateCount = termStatistic.candidateCount || 0;
                        const barWidth = `${Math.max(4, (candidateCount / maxCandidateCount) * 100)}%`;

                        return (
                            <article className="term-chart-row" key={termStatistic.termId}>
                                <div className="term-chart-label">
                                    <strong>{formatTermLabel(termStatistic)}</strong>
                                    <span>{termStatistic.address}</span>
                                </div>
                                <div className="term-chart-track">
                                    <div className="term-chart-bar" style={{width: barWidth}} />
                                </div>
                                <strong className="term-chart-value">{candidateCount}</strong>
                            </article>
                        );
                    })}
                </div>
            )}
        </section>
    );
}

export default TermStatisticsPage;
