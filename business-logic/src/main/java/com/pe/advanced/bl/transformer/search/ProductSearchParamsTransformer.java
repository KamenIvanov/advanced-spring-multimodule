package com.pe.advanced.bl.transformer.search;

import com.pe.advanced.bl.service.search.ProductQuery;
import com.pe.advanced.dao.api.product.ProductSearchParams;
import com.pe.advanced.domain.transformers.AbstractTransformer;

/**
 * A listing's request, as the search layer's parameter object.
 * <p>
 * It copies what a caller may ask for and nothing else. The fields that decide who sees what,
 * the owner and the set of statuses, are left untouched here and set by the service afterwards,
 * so that the one line which narrows a listing is the one line a reader has to find.
 * <p>
 * An absent sort field or direction is left alone rather than written as null, because the
 * parameter object has its own defaults and overwriting them with nothing is not the same as
 * not choosing.
 */
public class ProductSearchParamsTransformer extends AbstractTransformer<ProductQuery, ProductSearchParams> {

    public static final ProductSearchParamsTransformer instance = new ProductSearchParamsTransformer();

    private ProductSearchParamsTransformer() {
        // Singleton
    }

    @Override
    public void copyToOutput(ProductQuery query, ProductSearchParams params) {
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
    public ProductSearchParams createOutput(ProductQuery query) {
        final var params = new ProductSearchParams();

        if (query == null) {
            return params;
        }

        copyToOutput(query, params);
        return params;
    }
}
