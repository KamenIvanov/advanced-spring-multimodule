package com.pe.advanced.spring.config;

import com.pe.advanced.bl.service.CategoriesService;
import com.pe.advanced.bl.service.CategoryAssignmentsService;
import com.pe.advanced.bl.service.ProductsService;
import com.pe.advanced.bl.service.impl.category.CategoriesServiceImpl;
import com.pe.advanced.bl.service.impl.category.assignments.CategoryAssignmentsServiceImpl;
import com.pe.advanced.bl.service.impl.product.ProductsServiceImpl;
import com.pe.advanced.dao.api.category.CategoryDao;
import com.pe.advanced.dao.api.category.assignment.CategoryAssignmentDao;
import com.pe.advanced.dao.api.product.ProductDao;
import com.pe.advanced.domain.requester.CurrentRequesterProvider;
import org.springframework.context.annotation.Bean;

public class ServiceWorkersConfiguration {

    @Bean
    public ProductsService productsService(
            ProductDao productDao,
            CategoryAssignmentDao assignmentDao,
            CurrentRequesterProvider currentRequesterProvider
    ) {
        return new ProductsServiceImpl(productDao, assignmentDao, currentRequesterProvider);
    }

    @Bean
    public CategoriesService categoriesService(
            CategoryDao categoryDao,
            CategoryAssignmentDao assignmentDao,
            CurrentRequesterProvider currentRequesterProvider
    ) {
        return new CategoriesServiceImpl(categoryDao, assignmentDao, currentRequesterProvider);
    }

    @Bean
    public CategoryAssignmentsService categoryAssignmentsService(
            CategoryAssignmentDao assignmentDao,
            CategoryDao categoryDao,
            ProductDao productDao,
            CurrentRequesterProvider currentRequesterProvider
    ) {
        return new CategoryAssignmentsServiceImpl(assignmentDao, categoryDao, productDao, currentRequesterProvider);
    }
}
