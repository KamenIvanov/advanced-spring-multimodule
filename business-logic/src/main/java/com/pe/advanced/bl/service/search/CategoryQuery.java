package com.pe.advanced.bl.service.search;

import com.pe.advanced.dao.api.category.CategorySort;
import com.pe.advanced.dao.api.search.SortDirection;

import java.time.Instant;

/**
 * Everything a category listing is asked for: which page, in what order, and narrowed how.
 * <p>
 * It is the same shape as {@link ProductQuery} and for the same reasons, which is the point:
 * one rule about where a listing's arguments live rather than two, so that nobody has to
 * remember which resource passes values and which passes an object.
 * <p>
 * {@code page} is a zero-based index, already translated from the contract's one-based page.
 */
public record CategoryQuery(
        int page,
        int size,
        CategorySort sort,
        SortDirection direction,
        String name,
        Instant createdAfter,
        Instant createdBefore
) {
}
