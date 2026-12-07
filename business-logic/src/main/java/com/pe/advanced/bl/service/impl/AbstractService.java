package com.pe.advanced.bl.service.impl;

import com.pe.advanced.domain.AbstractUpdatable;
import com.pe.advanced.domain.exceptions.NotFoundException;
import com.pe.advanced.domain.requester.CurrentRequesterProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.function.Supplier;

public abstract class AbstractService {

    protected static final String MISSING_ENTITY = "No such entity.";
    protected static final String UNAUTHORIZED   = "Client is not authorized for this operation.";
    protected static final String UNAUTHENTICATED = "Client is not authenticated.";

    protected static final Logger logger = LoggerFactory.getLogger(AbstractService.class);

    private final CurrentRequesterProvider currentRequesterProvider;

    protected AbstractService(CurrentRequesterProvider currentRequesterProvider) {
        this.currentRequesterProvider = currentRequesterProvider;
    }

    /**
     * Who is making the current call. The services take the provider rather than the
     * identification, so that an operation's signature says what the operation is about and
     * nothing in this module knows whether the caller arrived over HTTP, with a token or from a
     * message.
     * <p>
     * The provider answers or it throws. There is no third outcome to guard against here: a
     * {@link com.pe.advanced.domain.requester.Requester} cannot be built without an
     * identification, so an unidentified caller never reaches this far.
     */
    protected UUID requesterId() {
        return currentRequesterProvider.getCurrent().id();
    }

    protected <Domain extends AbstractUpdatable<UUID>> Domain loadOrThrowNotFound(Supplier<Domain> domainSupplier) {
        final Domain entity = domainSupplier.get();
        if (entity == null) {
            throw new NotFoundException(MISSING_ENTITY);
        }
        return entity;
    }
}
