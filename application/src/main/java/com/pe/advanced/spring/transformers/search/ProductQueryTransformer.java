package com.pe.advanced.spring.transformers.search;

import com.pe.advanced.api.rest.search.ProductSearchParametersDto;
import com.pe.advanced.bl.service.search.ProductQuery;
import com.pe.advanced.domain.transformers.AbstractTransformer;
import com.pe.advanced.spring.rest.v1.search.PageArguments;
import com.pe.advanced.spring.transformers.SortDirectionTransformer;

/**
 * One query string, as the one argument the listings take.
 * <p>
 * Both listings translate the same parameters in the same way, so the translation lives here
 * rather than twice in two controllers. The one-based page the contract promises becomes the
 * zero-based index the search layer counts in on the way through, which is the last thing
 * {@link PageArguments} still does.
 */
public class ProductQueryTransformer extends AbstractTransformer<ProductSearchParametersDto, ProductQuery> {

    public static final ProductQueryTransformer instance = new ProductQueryTransformer();

    private ProductQueryTransformer() {
        // Singleton
    }

    @Override
    public ProductQuery createOutput(ProductSearchParametersDto input) {
        return new ProductQuery(
                PageArguments.index(input.getPage()),
                PageArguments.size(input.getSize()),
                ProductSortOptionTransformer.instance.createInput(input.getSort()),
                SortDirectionTransformer.instance.createInput(input.getDirection()),
                input.getQuery(),
                input.getCreatedAfter(),
                input.getCreatedBefore()
        );
    }
}
