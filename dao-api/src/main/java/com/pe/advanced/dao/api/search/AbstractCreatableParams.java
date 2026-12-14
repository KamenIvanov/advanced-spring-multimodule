package com.pe.advanced.dao.api.search;

import java.time.Instant;

/**
 * The criteria every searchable entity can be narrowed by, because every searchable entity is
 * creatable and therefore has a creation instant.
 * <p>
 * That is not an assumption: the searchable DAO already declares its entity as an
 * {@code AbstractCreatableEntity}, so a parameter object that reaches it describes something
 * with a {@code createdAt} column whether or not anybody wrote a filter for it.
 * <p>
 * The predicates are built once, by the searchable DAO itself, rather than by each
 * implementation. Fields in a shared base with a predicate in each subclass would mean a
 * parameter object that accepts a date range and quietly answers with everything, which is worse
 * than not offering the filter at all.
 * <p>
 * Both ends are inclusive and either may be absent. Their order is not checked here: a caller
 * that sends them the wrong way round is making a bad request, which is decided above this layer
 * while there is still somebody to answer.
 */
public abstract class AbstractCreatableParams<Sortable extends SortBy> extends AbstractParams<Sortable> {

    private Instant createdAfter;
    private Instant createdBefore;

    protected AbstractCreatableParams() {
        super();
    }

    protected AbstractCreatableParams(int page, int size) {
        super(page, size);
    }

    public Instant getCreatedAfter() {
        return createdAfter;
    }

    public void setCreatedAfter(Instant createdAfter) {
        this.createdAfter = createdAfter;
    }

    public Instant getCreatedBefore() {
        return createdBefore;
    }

    public void setCreatedBefore(Instant createdBefore) {
        this.createdBefore = createdBefore;
    }
}
