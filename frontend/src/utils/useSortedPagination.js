import {useMemo, useState} from "react";

function normalizeValue(value) {
    if (value === null || value === undefined) {
        return "";
    }

    if (value instanceof Date) {
        return value.getTime();
    }

    if (typeof value === "number") {
        return value;
    }

    if (typeof value === "boolean") {
        return value ? 1 : 0;
    }

    return String(value).toLowerCase();
}

function compareValues(leftValue, rightValue) {
    const normalizedLeft = normalizeValue(leftValue);
    const normalizedRight = normalizeValue(rightValue);

    if (normalizedLeft < normalizedRight) {
        return -1;
    }

    if (normalizedLeft > normalizedRight) {
        return 1;
    }

    return 0;
}

export function sortItems(items, sortOptions, sortKey, sortDirection) {
    const sortOption = sortOptions.find((option) => option.value === sortKey) || sortOptions[0];
    const direction = sortDirection === "desc" ? -1 : 1;

    return [...items].sort((leftItem, rightItem) => (
        compareValues(sortOption.getValue(leftItem), sortOption.getValue(rightItem)) * direction
    ));
}

export function useSortedPagination(items, sortOptions, defaultSortKey, defaultSortDirection = "asc") {
    const [sortKey, setSortKeyState] = useState(defaultSortKey || sortOptions[0]?.value || "");
    const [sortDirection, setSortDirectionState] = useState(defaultSortDirection);
    const [pageSize, setPageSizeState] = useState(10);
    const [currentPage, setCurrentPage] = useState(1);

    const sortedItems = useMemo(() => (
        sortItems(items, sortOptions, sortKey, sortDirection)
    ), [items, sortOptions, sortKey, sortDirection]);

    const pageCount = Math.max(1, Math.ceil(sortedItems.length / pageSize));
    const safeCurrentPage = Math.min(currentPage, pageCount);
    const firstItemIndex = sortedItems.length === 0 ? 0 : (safeCurrentPage - 1) * pageSize;
    const lastItemIndex = Math.min(firstItemIndex + pageSize, sortedItems.length);
    const paginatedItems = sortedItems.slice(firstItemIndex, lastItemIndex);

    function setSortKey(sortValue) {
        setSortKeyState(sortValue);
        setCurrentPage(1);
    }

    function setSortDirection(direction) {
        setSortDirectionState(direction);
        setCurrentPage(1);
    }

    function setPageSize(size) {
        setPageSizeState(size);
        setCurrentPage(1);
    }

    return {
        sortedItems,
        paginatedItems,
        sortKey,
        setSortKey,
        sortDirection,
        setSortDirection,
        pageSize,
        setPageSize,
        currentPage: safeCurrentPage,
        pageCount,
        firstItemIndex,
        lastItemIndex,
        totalItems: sortedItems.length,
        previousPage: () => setCurrentPage((page) => Math.max(1, page - 1)),
        nextPage: () => setCurrentPage((page) => Math.min(pageCount, page + 1)),
    };
}
