package com.pe.advanced.spring.transformers.category.assignment;

import com.pe.advanced.api.dto.category.assignment.ProductAssignmentOutcomeDto;
import com.pe.advanced.api.dto.category.assignment.ProductAssignmentResultDto;
import com.pe.advanced.bl.service.ProductAssignmentResult;
import com.pe.advanced.domain.transformers.AbstractTransformer;

/**
 * One outcome, as the wire describes it.
 * <p>
 * The switch has no default branch, and that is the whole value of the sealed interface behind
 * it: a fifth outcome added to the domain stops this class from compiling instead of arriving
 * at a client as a silent omission.
 */
public class ProductAssignmentResultTransformer extends AbstractTransformer<ProductAssignmentResult, ProductAssignmentResultDto> {

    public static final ProductAssignmentResultTransformer instance = new ProductAssignmentResultTransformer();

    private ProductAssignmentResultTransformer() {
        // Singleton
    }

    @Override
    public void copyToOutput(ProductAssignmentResult result, ProductAssignmentResultDto dto) {
        super.copyToOutput(result, dto);

        dto.setProductId(result.productId());

        switch (result) {
            case ProductAssignmentResult.Assigned assigned -> {
                dto.setOutcome(ProductAssignmentOutcomeDto.ASSIGNED);
                dto.setAssignmentId(assigned.assignment().getId());
            }
            case ProductAssignmentResult.AlreadyAssigned _ -> dto.setOutcome(ProductAssignmentOutcomeDto.ALREADY_ASSIGNED);
            case ProductAssignmentResult.ProductNotFound _ -> dto.setOutcome(ProductAssignmentOutcomeDto.PRODUCT_NOT_FOUND);
            case ProductAssignmentResult.ProductArchived _ -> dto.setOutcome(ProductAssignmentOutcomeDto.PRODUCT_ARCHIVED);
        }
    }

    @Override
    public ProductAssignmentResultDto createOutput(ProductAssignmentResult result) {
        if (result == null) {
            return null;
        }

        final var dto = new ProductAssignmentResultDto();
        copyToOutput(result, dto);
        return dto;
    }
}
