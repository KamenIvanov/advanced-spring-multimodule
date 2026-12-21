package com.pe.advanced.bl.service.impl.category;

import com.pe.advanced.bl.service.CategoriesService;
import com.pe.advanced.bl.service.impl.AbstractCrudService;
import com.pe.advanced.bl.service.search.CategoryQuery;
import com.pe.advanced.bl.transformer.search.CategorySearchParamsTransformer;
import com.pe.advanced.bl.transformer.category.NewCategoryTransformer;
import com.pe.advanced.bl.transformer.category.UpdateCategoryTransformer;
import com.pe.advanced.dao.api.category.CategoryDao;
import com.pe.advanced.dao.api.category.assignment.CategoryAssignmentDao;
import com.pe.advanced.dao.api.search.ResultPage;
import com.pe.advanced.domain.category.Category;
import com.pe.advanced.domain.category.CategoryStatus;
import com.pe.advanced.domain.category.NewCategory;
import com.pe.advanced.domain.category.UpdateCategory;
import com.pe.advanced.domain.exceptions.AuthorizationException;
import com.pe.advanced.domain.requester.CurrentRequesterProvider;
import com.pe.advanced.domain.transformers.Transformer;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class CategoriesServiceImpl extends AbstractCrudService<NewCategory, UpdateCategory, Category, CategoryDao> implements CategoriesService {

    /**
     * What an anonymous reader may see. Archived is excluded because nothing can be assigned to
     * one, so offering it in a list a caller chooses from is an invitation to a 409.
     */
    private static final Set<CategoryStatus> USABLE = EnumSet.complementOf(EnumSet.of(CategoryStatus.ARCHIVED));

    private final CategoryAssignmentDao assignmentDao;

    public CategoriesServiceImpl(CategoryDao dao, CategoryAssignmentDao assignmentDao, CurrentRequesterProvider currentRequesterProvider) {
        super(dao, currentRequesterProvider);
        this.assignmentDao = assignmentDao;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        super.delete(id);
        assignmentDao.deleteAllForCategory(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultPage<Category> getCategories(CategoryQuery query) {
        final var params = CategorySearchParamsTransformer.instance.createOutput(query);
        params.setStatuses(USABLE);

        return getDao().search(params);
    }

    @Override
    @Transactional
    public void changeStatus(UUID id, CategoryStatus newStatus) {
        final var requesterId = requesterId();

        final var category = loadOrThrowNotFound(() -> getDao().loadById(id));

        // Can the requester modify the entity?
        authorize(category, requesterId);

        if (category.getStatus() == newStatus) {
            return;
        }

        category.transitionTo(newStatus);
        category.setUpdatedById(requesterId);

        getDao().update(category);
    }

    @Override
    protected Transformer<NewCategory, Category> getCreateTransformer() {
        return NewCategoryTransformer.instance;
    }

    @Override
    protected Transformer<UpdateCategory, Category> getUpdateTransformer() {
        return UpdateCategoryTransformer.instance;
    }

    @Override
    protected void authorize(Category domain, UUID requesterId) {
        if (!domain.getCreatedById().equals(requesterId)) {
            throw new AuthorizationException(UNAUTHORIZED);
        }
    }
}
