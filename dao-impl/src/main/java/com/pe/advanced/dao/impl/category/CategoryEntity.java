package com.pe.advanced.dao.impl.category;

import com.pe.advanced.dao.impl.AbstractAuditableEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "CATEGORIES")
public class CategoryEntity extends AbstractAuditableEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CategoryStatusEntity status;

    public CategoryEntity() {
        // POJO
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CategoryStatusEntity getStatus() {
        return status;
    }

    public void setStatus(CategoryStatusEntity active) {
        this.status = active;
    }
}
