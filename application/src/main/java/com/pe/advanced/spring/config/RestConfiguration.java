package com.pe.advanced.spring.config;

import com.pe.advanced.api.json.JsonMapperSingleton;
import com.pe.advanced.bl.service.CategoriesService;
import com.pe.advanced.bl.service.CategoryAssignmentsService;
import com.pe.advanced.bl.service.ProductsService;
import com.pe.advanced.domain.requester.CurrentRequesterProvider;
import com.pe.advanced.spring.exception.GeneralExceptionHandler;
import com.pe.advanced.spring.requester.RequesterContextProvider;
import com.pe.advanced.spring.rest.v1.precondition.IfMatchVersionProvider;
import com.pe.advanced.spring.rest.v1.pub.CategoriesFilteringRestServiceImpl;
import com.pe.advanced.spring.rest.v1.pub.ProductsFilteringRestServiceImpl;
import com.pe.advanced.spring.rest.v1.secured.CategoryAssignmentsRestServiceImpl;
import com.pe.advanced.spring.rest.v1.secured.ProductsRestServiceImpl;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.json.JsonMapper;

/**
 * The HTTP surface, declared rather than scanned, for the reason Chapter 13 Part 1 gave: a list
 * that has to be edited is a list somebody reads.
 */
public class RestConfiguration {

    @Bean
    public EndpointsListener endpointsListener() {
        return EndpointsListener.instance;
    }

    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapperSingleton.instance.getJsonMapper();
    }

    @Bean
    public GeneralExceptionHandler exceptionHandler() {
        return new GeneralExceptionHandler();
    }

    @Bean
    public CurrentRequesterProvider currentRequesterProvider() {
        return new RequesterContextProvider();
    }

    @Bean
    public IfMatchVersionProvider ifMatchVersionProvider() {
        return new IfMatchVersionProvider();
    }

    @Bean
    public ProductsRestServiceImpl productsRestService(
            ProductsService productsService,
            IfMatchVersionProvider expectedVersionProvider
    ) {
        return new ProductsRestServiceImpl(productsService, expectedVersionProvider);
    }

    @Bean
    public ProductsFilteringRestServiceImpl productsFilteringRestService(ProductsService productsService) {
        return new ProductsFilteringRestServiceImpl(productsService);
    }

    @Bean
    public CategoriesFilteringRestServiceImpl categoriesFilteringRestService(CategoriesService categoriesService) {
        return new CategoriesFilteringRestServiceImpl(categoriesService);
    }

    @Bean
    public CategoryAssignmentsRestServiceImpl categoryAssignmentsRestService(CategoryAssignmentsService assignmentsService) {
        return new CategoryAssignmentsRestServiceImpl(assignmentsService);
    }
}
