package com.pe.advanced.bl.service.impl.product;

import com.pe.advanced.bl.service.ProductsService;
import com.pe.advanced.bl.service.impl.AbstractCrudService;
import com.pe.advanced.bl.service.search.ProductQuery;
import com.pe.advanced.bl.transformer.product.NewProductTransformer;
import com.pe.advanced.bl.transformer.product.UpdateProductTransformer;
import com.pe.advanced.dao.api.category.assignment.CategoryAssignmentDao;
import com.pe.advanced.dao.api.product.ProductDao;
import com.pe.advanced.dao.api.product.ProductSearchParams;
import com.pe.advanced.dao.api.search.ResultPage;
import com.pe.advanced.domain.exceptions.AuthorizationException;
import com.pe.advanced.domain.exceptions.NotFoundException;
import com.pe.advanced.domain.product.NewProduct;
import com.pe.advanced.domain.product.Product;
import com.pe.advanced.domain.product.ProductStatus;
import com.pe.advanced.domain.product.UpdateProduct;
import com.pe.advanced.domain.requester.CurrentRequesterProvider;
import com.pe.advanced.domain.transformers.Transformer;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class ProductsServiceImpl extends AbstractCrudService<NewProduct, UpdateProduct, Product, ProductDao> implements ProductsService {

    /**
     * Everything an anonymous reader may see. A draft is excluded because it has never been
     * published; an archived product is not, because it may still be linked to from somewhere and
     * the status field is what tells the reader it cannot be ordered.
     */
    private static final Set<ProductStatus> PUBLISHED = EnumSet.complementOf(EnumSet.of(ProductStatus.DRAFT));

    private final CategoryAssignmentDao assignmentDao;

    public ProductsServiceImpl(ProductDao dao, CategoryAssignmentDao assignmentDao, CurrentRequesterProvider currentRequesterProvider) {
        super(dao, currentRequesterProvider);
        this.assignmentDao = assignmentDao;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        super.delete(id);
        assignmentDao.deleteAllForProduct(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultPage<Product> getProducts(ProductQuery query) {
        final var params = params(query);
        params.setStatuses(PUBLISHED);
        return getDao().search(params);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultPage<Product> getOwnProducts(ProductQuery query) {
        final var params = params(query);
        params.setCreatedById(requesterId());
        return getDao().search(params);
    }

    @Override
    @Transactional(readOnly = true)
    public Product loadPublicById(UUID id) {
        final var product = loadOrThrowNotFound(() -> getDao().loadById(id));

        // A draft has never been published, so to an anonymous reader it does not exist. Saying
        // "forbidden" instead would confirm that the identification is a real product.
        if (product.getStatus() == ProductStatus.DRAFT) {
            throw new NotFoundException(MISSING_ENTITY);
        }

        return product;
    }

    @Override
    @Transactional
    public Product changeStatus(UUID id, ProductStatus newStatus, Integer expectedVersion) {
        final var requesterId = requesterId();

        final var product = loadOrThrowNotFound(() -> getDao().loadById(id));

        // Can the requester modify the entity?
        authorize(product, requesterId);

        if (product.getStatus() == newStatus) {
            return product;
        }

        product.transitionTo(newStatus);
        product.setUpdatedById(requesterId);

        return getDao().update(product, expectedVersion);
    }

    @Override
    protected Transformer<NewProduct, Product> getCreateTransformer() {
        return NewProductTransformer.instance;
    }

    @Override
    protected Transformer<UpdateProduct, Product> getUpdateTransformer() {
        return UpdateProductTransformer.instance;
    }

    @Override
    protected void authorize(Product domain, UUID requesterId) {
        if (!domain.getCreatedById().equals(requesterId)) {
            throw new AuthorizationException(UNAUTHORIZED);
        }
    }

    /**
     * An absent sort field or direction keeps whatever the parameter object defaults to, rather
     * than overwriting it with null.
     */
    private static ProductSearchParams params(ProductQuery query) {
        final var params = new ProductSearchParams();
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

        return params;
    }
}
