package com.pe.advanced.dao.api.category;

import com.pe.advanced.dao.api.search.AbstractCreatableParams;
import com.pe.advanced.domain.category.CategoryStatus;

import java.util.Set;

public class CategorySearchParams extends AbstractCreatableParams<CategorySort> {

    private String name;
    private Set<CategoryStatus> statuses;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<CategoryStatus> getStatuses() {
        return statuses;
    }

    public void setStatuses(Set<CategoryStatus> statuses) {
        this.statuses = statuses;
    }
}
