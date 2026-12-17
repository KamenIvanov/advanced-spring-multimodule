package com.pe.advanced.spring.rest.v1.pub;

import com.pe.advanced.api.dto.category.CategoriesDescriptionsDto;
import com.pe.advanced.api.rest.pub.category.CategoriesFilteringRestService;
import com.pe.advanced.api.rest.search.CategorySearchParametersDto;
import com.pe.advanced.bl.service.CategoriesService;
import com.pe.advanced.spring.transformers.category.CategoriesDescriptionsTransformer;
import com.pe.advanced.spring.transformers.search.CategoryQueryTransformer;
import org.springframework.web.bind.annotation.RestController;

/**
 * The categories, with no requester anywhere in them, for the same reason the public product
 * catalogue has none.
 */
@RestController
public class CategoriesFilteringRestServiceImpl implements CategoriesFilteringRestService {

    private final CategoriesService categoriesService;

    public CategoriesFilteringRestServiceImpl(CategoriesService categoriesService) {
        this.categoriesService = categoriesService;
    }

    @Override
    public CategoriesDescriptionsDto getCategories(CategorySearchParametersDto parameters) {
        final var query = CategoryQueryTransformer.instance.createOutput(parameters);
        final var page = categoriesService.getCategories(query);
        return CategoriesDescriptionsTransformer.instance.createOutput(page);
    }
}
