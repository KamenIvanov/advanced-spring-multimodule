package com.pe.advanced.spring.transformers.search;

import com.pe.advanced.api.dto.category.CategorySortOptionDto;
import com.pe.advanced.dao.api.category.CategorySort;
import com.pe.advanced.domain.transformers.AbstractEnumTransformer;

public class CategorySortOptionTransformer extends AbstractEnumTransformer<CategorySort, CategorySortOptionDto> {

    public static final CategorySortOptionTransformer instance = new CategorySortOptionTransformer();

    private CategorySortOptionTransformer() {
        super(CategorySort.class, CategorySortOptionDto.class);
    }
}
