package com.pe.advanced.bl.transformer.search;

import com.pe.advanced.bl.service.search.CategoryQuery;
import com.pe.advanced.dao.api.category.CategorySearchParams;
import com.pe.advanced.domain.transformers.AbstractTransformer;

/**
 * A listing's request, as the search layer's parameter object.
 * <p>
 * It copies what a caller may ask for and nothing else. The field that decides what may be seen,
 * the set of statuses, is left untouched here and set by the service afterwards,
 * so that the one line which narrows a listing is the one line a reader has to find.
 * <p>
 * An absent sort field or direction is left alone rather than written as null, because the
 * parameter object has its own defaults and overwriting them with nothing is not the same as
 * not choosing.
 */
public class CategorySearchParamsTransformer extends AbstractTransformer<CategoryQuery, CategorySearchParams> {

    public static final CategorySearchParamsTransformer instance = new CategorySearchParamsTransformer();

    private CategorySearchParamsTransformer() {
        // Singleton
    }

    @Override
    public void copyToOutput(CategoryQuery query, CategorySearchParams params) {
        super.copyToOutput(query, params);

        params.setPage(query.page());
        params.setSize(query.size());
        params.setName(query.name());
        params.setCreatedAfter(query.createdAfter());
        params.setCreatedBefore(query.createdBefore());

        if (query.sort() != null) {
            params.setSortBy(query.sort());
        }
        if (query.direction() != null) {
            params.setSortDirection(query.direction());
        }
    }

    @Override
    public CategorySearchParams createOutput(CategoryQuery query) {
        final var params = new CategorySearchParams();

        if (query == null) {
            return params;
        }

        copyToOutput(query, params);
        return params;
    }
}
