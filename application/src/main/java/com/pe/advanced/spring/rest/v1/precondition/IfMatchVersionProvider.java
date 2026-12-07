package com.pe.advanced.spring.rest.v1.precondition;

import com.pe.advanced.api.rest.HeaderConstants;
import com.pe.advanced.domain.exceptions.ValidationException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * The version of the entity the caller was looking at when it decided to change it, read from
 * the standard conditional-request header.
 * <p>
 * A bean rather than a static call, so that the operations which need a precondition receive one
 * instead of reaching for it. There is no interface, because there is one implementation and one
 * caller, both in this module: a second transport for a precondition is not something this
 * project has, and an abstraction with one case is a line nobody can delete later.
 * <p>
 * The contract documents the header as required on every write, so an absent one is a bad request
 * rather than a write without a precondition. Treating it as optional would mean the callers that
 * send it are the only ones at risk of a 409, which is the wrong way round.
 */
public class IfMatchVersionProvider {

    /**
     * @return the version the caller read
     * @throws ValidationException when the request carries none, or one that is not a version
     */
    public int getExpected() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            throw new IllegalStateException("There is no current request");
        }

        final var header = attributes.getRequest().getHeader(HeaderConstants.IF_MATCH);
        if (header == null || header.isBlank()) {
            throw new ValidationException("The '" + HeaderConstants.IF_MATCH + "' header is required, carrying the version the entity had when it was read.");
        }

        try {
            return Integer.parseInt(header.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("The '" + HeaderConstants.IF_MATCH + "' header must be the entity's version, which is a whole number.", e);
        }
    }
}
