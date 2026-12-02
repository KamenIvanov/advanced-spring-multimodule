package com.pe.advanced.spring.rest.v1;

import com.pe.advanced.domain.requester.CurrentRequesterProvider;
import com.pe.advanced.spring.rest.v1.precondition.IfMatchVersionProvider;

import java.util.UUID;

/**
 * What every secured resource needs from the request it is answering, and nothing else.
 * <p>
 * Both of these arrive through a bean rather than as a method argument, because both are facts
 * about the request rather than data the operation was sent. Both are resolved here and passed on
 * as arguments, so that nothing behind this layer reads either from an ambient context. Only the
 * requester has an interface, because only the requester has a second implementation coming.
 */
public abstract class AbstractRestServiceImpl<ServiceWorker> {

    private final ServiceWorker serviceWorker;
    private final CurrentRequesterProvider currentRequesterProvider;
    private final IfMatchVersionProvider expectedVersionProvider;

    protected AbstractRestServiceImpl(
            ServiceWorker serviceWorker,
            CurrentRequesterProvider currentRequesterProvider,
            IfMatchVersionProvider expectedVersionProvider
    ) {
        this.serviceWorker = serviceWorker;
        this.currentRequesterProvider = currentRequesterProvider;
        this.expectedVersionProvider = expectedVersionProvider;
    }

    protected ServiceWorker getServiceWorker() {
        return serviceWorker;
    }

    /** The identification of whoever is making the current request. */
    protected UUID currentRequesterId() {
        return currentRequesterProvider.getCurrent().id();
    }

    /** The version the caller read, which a write refuses to proceed without. */
    protected int expectedVersion() {
        return expectedVersionProvider.getExpected();
    }
}
