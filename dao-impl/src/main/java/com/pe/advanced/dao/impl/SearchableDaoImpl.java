package com.pe.advanced.dao.impl;

import com.pe.advanced.dao.api.search.*;
import com.pe.advanced.domain.AbstractCreatable;
import com.pe.advanced.domain.transformers.BiTransformer;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Validator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;

import java.util.ArrayList;
import java.util.List;

import static com.pe.advanced.dao.api.search.Paging.DEFAULT_SIZE;
import static com.pe.advanced.dao.api.search.Paging.FIRST_PAGE;

public abstract class SearchableDaoImpl<
        IdType,
        Domain extends AbstractCreatable<IdType>,
        Entity extends AbstractCreatableEntity,
        Repo extends CrudRepository<Entity, IdType> & JpaSpecificationExecutor<Entity>,
        Params extends AbstractCreatableParams<? extends SortBy>
    > extends CrudDaoImpl<IdType, Domain, Entity, Repo> implements SearchableDao<Domain, Params> {

    protected static final Sort ID_DESC_SORT = Sort.by(Sort.Direction.DESC, "id");
    protected static final Sort CREATED_AT_DESC_SORT = Sort.by("createdAt").descending().and(ID_DESC_SORT);

    protected SearchableDaoImpl(Repo repository, BiTransformer<Entity, Domain> transformer, Validator validator) {
        super(repository, transformer, validator);
    }

    @Override
    public ResultPage<Domain> search(Params params) {
        final Pageable pageable = toPage(params);
        final Specification<Entity> spec = params == null
                ? Specification.unrestricted()
                : createdWithin(params).and(createSpecification(params));
        final Page<Entity> result = repository.findAll(spec, pageable);
        final List<Domain> content = result.getContent()
                .stream()
                .map(transformer::createOutput)
                .toList();

        return new ResultPage<>(result.getTotalPages(), result.getTotalElements(), content);
    }

    private Pageable toPage(Params criteria) {
        if (criteria == null) {
            return PageRequest.of(FIRST_PAGE, DEFAULT_SIZE, CREATED_AT_DESC_SORT);
        }

        return PageRequest.of(
                criteria.getPage(),
                criteria.getSize(),
                getSortOrDefault(criteria.getSortBy(), criteria.getSortDirection())
        );
    }

    private Sort getSortOrDefault(SortBy field, SortDirection direction) {
        if (field == null) {
            return CREATED_AT_DESC_SORT;
        }

        var orderDirection = switch (direction) {
            case ASC -> Sort.Direction.ASC;
            case null, default -> Sort.Direction.DESC; // Handles both null and DESC
        };

        // ID as tiebreaker ensures stable pagination when sortBy field has equal values
        return Sort.by(orderDirection, field.getPropertyName()).and(ID_DESC_SORT);
    }

    /**
     * The creation range, which every searchable entity has because every one of them is
     * creatable. It is combined with whatever the implementation adds, so that declaring the
     * fields on the shared parameter object is enough to make them work and no implementation
     * can forget them.
     * <p>
     * Both ends are inclusive, which is what "created after this date" means to somebody reading
     * a catalogue rather than writing a query.
     */
    private Specification<Entity> createdWithin(Params params) {
        return (root, query, cb) -> {
            final List<Predicate> predicates = new ArrayList<>();

            if (params.getCreatedAfter() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), params.getCreatedAfter()));
            }

            if (params.getCreatedBefore() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), params.getCreatedBefore()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    protected abstract Specification<Entity> createSpecification(Params params);
}
