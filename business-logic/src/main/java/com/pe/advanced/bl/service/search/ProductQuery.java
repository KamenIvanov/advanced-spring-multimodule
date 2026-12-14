package com.pe.advanced.bl.service.search;

import com.pe.advanced.dao.api.product.ProductSort;
import com.pe.advanced.dao.api.search.SortDirection;

import java.time.Instant;

/**
 * Everything a product listing is asked for: which page, in what order, and narrowed how.
 * <p>
 * It exists rather than a row of positional arguments because there were six of them and the
 * seventh and eighth would have been two instants of the same type standing next to each other,
 * where swapping the two is invisible to the compiler and to a reader. It carries the paging and
 * the sorting as well as the filters, so that there is one rule rather than a line drawn between
 * arguments that happened to arrive first and arguments that arrived later.
 * <p>
 * It is this layer's own type on purpose. The search layer already has a parameter object with
 * every field on it, including the created-by and the status set, and those two are what the
 * services set themselves to decide who may see what. Accepting that object here would let a
 * caller overwrite both, and the ownership filter and the exclusion of drafts would become
 * requests rather than guarantees.
 * <p>
 * {@code page} is a zero-based index, already translated from the contract's one-based page.
 * An absent sort field or direction keeps whatever the search layer defaults to, and an absent
 * filter matches everything.
 *
 * @param name text contained in the product's name, or null to match every name
 */
public record ProductQuery(
        int page,
        int size,
        ProductSort sort,
        SortDirection direction,
        String name,
        Instant createdAfter,
        Instant createdBefore
) {
}
