package com.pe.advanced.spring.transformers.search;

import com.pe.advanced.api.rest.search.CategorySearchParametersDto;
import com.pe.advanced.bl.service.search.CategoryQuery;
import com.pe.advanced.domain.transformers.AbstractTransformer;
import com.pe.advanced.spring.rest.v1.search.PageArguments;
import com.pe.advanced.spring.transformers.SortDirectionTransformer;

public class CategoryQueryTransformer extends AbstractTransformer<CategorySearchParametersDto, CategoryQuery> {

    public static final CategoryQueryTransformer instance = new CategoryQueryTransformer();

    private CategoryQueryTransformer() {
        // Singleton
    }

    @Override
    public CategoryQuery createOutput(CategorySearchParametersDto input) {
        return new CategoryQuery(
                PageArguments.index(input.getPage()),
                PageArguments.size(input.getSize()),
                CategorySortOptionTransformer.instance.createInput(input.getSort()),
                SortDirectionTransformer.instance.createInput(input.getDirection()),
                input.getQuery(),
                input.getCreatedAfter(),
                input.getCreatedBefore()
        );
    }
}
