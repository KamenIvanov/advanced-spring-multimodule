package com.pe.advanced.spring.rest.v1.secured;

import com.pe.advanced.api.dto.category.assignment.AssignProductsDto;
import com.pe.advanced.api.dto.category.assignment.ProductAssignmentResultsDto;
import com.pe.advanced.api.rest.secured.category.CategoryAssignmentsRestService;
import com.pe.advanced.bl.service.CategoryAssignmentsService;
import com.pe.advanced.spring.transformers.category.assignment.ProductAssignmentResultTransformer;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * The batch, and the two status codes that are not the default.
 * <p>
 * Both {@code @ResponseStatus} annotations are here rather than on the contract, for the reason
 * Part 1 found with {@code @RestController}: an annotation that Spring reads off the handler is
 * read off the class it is declared on, and a declaration on the interface is a declaration
 * that may or may not be found. The contract documents the two codes; this is what produces
 * them, and there is a test for each.
 */
@RestController
public class CategoryAssignmentsRestServiceImpl implements CategoryAssignmentsRestService {

    private final CategoryAssignmentsService assignmentsService;

    public CategoryAssignmentsRestServiceImpl(CategoryAssignmentsService assignmentsService) {
        this.assignmentsService = assignmentsService;
    }

    @Override
    @ResponseStatus(HttpStatus.MULTI_STATUS)
    public ProductAssignmentResultsDto assignProducts(UUID id, AssignProductsDto assignProductsDto) {
        final var results = assignmentsService.assignProducts(id, assignProductsDto.getProductIds());
        final var dtos = ProductAssignmentResultTransformer.instance.createOutput(results);
        return new ProductAssignmentResultsDto(dtos);
    }

    @Override
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignProduct(UUID id, UUID productId) {
        assignmentsService.unassignProduct(id, productId);
    }
}
