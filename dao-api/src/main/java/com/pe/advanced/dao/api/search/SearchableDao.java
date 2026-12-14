package com.pe.advanced.dao.api.search;

public interface SearchableDao<Type, Params extends AbstractCreatableParams<? extends SortBy>> {

    ResultPage<Type> search(Params params);
}
