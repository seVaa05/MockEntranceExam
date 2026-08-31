function ListControls({
    sortOptions,
    pagination,
}) {
    return (
        <div className="list-controls">
            <label>
                Sort by
                <select value={pagination.sortKey} onChange={(event) => pagination.setSortKey(event.target.value)}>
                    {sortOptions.map((sortOption) => (
                        <option key={sortOption.value} value={sortOption.value}>
                            {sortOption.label}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Direction
                <select value={pagination.sortDirection} onChange={(event) => pagination.setSortDirection(event.target.value)}>
                    <option value="asc">Ascending</option>
                    <option value="desc">Descending</option>
                </select>
            </label>

            <label>
                Per page
                <select value={pagination.pageSize} onChange={(event) => pagination.setPageSize(Number(event.target.value))}>
                    <option value={5}>5</option>
                    <option value={10}>10</option>
                    <option value={20}>20</option>
                    <option value={50}>50</option>
                </select>
            </label>

            <div className="pagination-controls">
                <span>
                    {pagination.totalItems === 0
                        ? "0 results"
                        : `${pagination.firstItemIndex + 1}-${pagination.lastItemIndex} of ${pagination.totalItems}`}
                </span>
                <button type="button" className="ghost-button" onClick={pagination.previousPage} disabled={pagination.currentPage <= 1}>
                    Previous
                </button>
                <strong>{pagination.currentPage} / {pagination.pageCount}</strong>
                <button type="button" className="ghost-button" onClick={pagination.nextPage} disabled={pagination.currentPage >= pagination.pageCount}>
                    Next
                </button>
            </div>
        </div>
    );
}

export default ListControls;
