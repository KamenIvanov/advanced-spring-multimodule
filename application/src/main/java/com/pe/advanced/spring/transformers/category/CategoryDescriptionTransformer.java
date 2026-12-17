package com.pe.advanced.spring.transformers.category;

import com.pe.advanced.api.dto.category.CategoryDescriptionDto;
import com.pe.advanced.domain.category.Category;
import com.pe.advanced.spring.transformers.AbstractCreatableTransformer;

/**
 * The public projection of a category: what it is called and what it is for. The status is not
 * here, because the listing only ever returns categories a caller may use, so a field telling
 * the reader which ones those are would carry no information.
 */
public class CategoryDescriptionTransformer extends AbstractCreatableTransformer<Category, CategoryDescriptionDto> {

    public static final CategoryDescriptionTransformer instance = new CategoryDescriptionTransformer();

    private CategoryDescriptionTransformer() {
        // Singleton
    }

    @Override
    public void copyToOutput(Category category, CategoryDescriptionDto dto) {
        super.copyToOutput(category, dto);

        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
    }

    @Override
    public CategoryDescriptionDto createOutput(Category category) {
        if (category == null) {
            return null;
        }

        final var dto = new CategoryDescriptionDto();
        copyToOutput(category, dto);
        return dto;
    }
}
