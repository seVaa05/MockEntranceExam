function ListControls({
    sortOptions,
    sortKey,
    sortDirection,
    pageSize,
    currentPage,
    pageCount,
    totalItems,
    firstItemIndex,
    lastItemIndex,
    onSortKeyChange,
    onSortDirectionChange,
    onPageSizeChange,
    onPreviousPage,
    onNextPage,
}) {
    return (
        <div className="list-controls">
            <label>
                Sort by
                <select value={sortKey} onChange={(event) => onSortKeyChange(event.target.value)}>
                    {sortOptions.map((sortOption) => (
                        <option key={sortOption.value} value={sortOption.value}>
                            {sortOption.label}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Direction
                <select value={sortDirection} onChange={(event) => onSortDirectionChange(event.target.value)}>
                    <option value="asc">Ascending</option>
                    <option value="desc">Descending</option>
                </select>
            </label>

            <label>
                Per page
                <select value={pageSize} onChange={(event) => onPageSizeChange(Number(event.target.value))}>
                    <option value={5}>5</option>
                    <option value={10}>10</option>
                    <option value={20}>20</option>
                    <option value={50}>50</option>
                </select>
            </label>

            <div className="pagination-controls">
                <span>
                    {totalItems === 0
                        ? "0 results"
                        : `${firstItemIndex + 1}-${lastItemIndex} of ${totalItems}`}
                </span>
                <button type="button" className="ghost-button" onClick={onPreviousPage} disabled={currentPage <= 1}>
                    Previous
                </button>
                <strong>{currentPage} / {pageCount}</strong>
                <button type="button" className="ghost-button" onClick={onNextPage} disabled={currentPage >= pageCount}>
                    Next
                </button>
            </div>
        </div>
    );
}

export default ListControls;
