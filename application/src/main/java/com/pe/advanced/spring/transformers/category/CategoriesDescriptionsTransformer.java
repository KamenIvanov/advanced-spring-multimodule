package com.pe.advanced.spring.transformers.category;

import com.pe.advanced.api.dto.category.CategoriesDescriptionsDto;
import com.pe.advanced.dao.api.search.ResultPage;
import com.pe.advanced.domain.category.Category;
import com.pe.advanced.domain.transformers.AbstractTransformer;

import java.util.List;

public class CategoriesDescriptionsTransformer extends AbstractTransformer<ResultPage<Category>, CategoriesDescriptionsDto> {

    public static final CategoriesDescriptionsTransformer instance = new CategoriesDescriptionsTransformer();

    private CategoriesDescriptionsTransformer() {
        // Singleton
    }

    @Override
    public CategoriesDescriptionsDto createOutput(ResultPage<Category> page) {
        if (page == null) {
            return new CategoriesDescriptionsDto(0, 0L, List.of());
        }

        return new CategoriesDescriptionsDto(
                page.totalPages(),
                page.totalHits(),
                CategoryDescriptionTransformer.instance.createOutput(page.elements())
        );
    }
}
