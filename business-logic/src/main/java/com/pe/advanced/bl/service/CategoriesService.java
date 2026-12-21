package com.pe.advanced.bl.service;

import com.pe.advanced.bl.service.search.CategoryQuery;
import com.pe.advanced.dao.api.search.ResultPage;
import com.pe.advanced.domain.category.Category;
import com.pe.advanced.domain.category.CategoryStatus;
import com.pe.advanced.domain.category.NewCategory;
import com.pe.advanced.domain.category.UpdateCategory;

import java.util.UUID;

public interface CategoriesService extends CrudService<NewCategory, UpdateCategory, Category> {

    /**
     * The categories as anybody may read them, which is every category that can still be used.
     * An archived one is excluded: the list exists so that a caller can choose where to put a
     * product, and nothing can be put into an archived category.
     */
    ResultPage<Category> getCategories(CategoryQuery query);

    void changeStatus(UUID id, CategoryStatus newStatus);
}
