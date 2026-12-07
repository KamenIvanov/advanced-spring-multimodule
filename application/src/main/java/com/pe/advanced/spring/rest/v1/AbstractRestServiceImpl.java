package com.pe.advanced.spring.rest.v1;

import com.pe.advanced.spring.rest.v1.precondition.IfMatchVersionProvider;

/**
 * What a secured resource needs from the request beyond the data it was sent.
 * <p>
 * Only the precondition is here. Who is calling is resolved by the business layer, which takes
 * the provider in its constructor, so an operation's signature says what the operation is about
 * and this class never learns the caller's identification at all.
 */
public abstract class AbstractRestServiceImpl<ServiceWorker> {

    private final ServiceWorker serviceWorker;
    private final IfMatchVersionProvider expectedVersionProvider;

    protected AbstractRestServiceImpl(ServiceWorker serviceWorker, IfMatchVersionProvider expectedVersionProvider) {
        this.serviceWorker = serviceWorker;
        this.expectedVersionProvider = expectedVersionProvider;
    }

    protected ServiceWorker getServiceWorker() {
        return serviceWorker;
    }

    /** The version the caller read, which a write refuses to proceed without. */
    protected int expectedVersion() {
        return expectedVersionProvider.getExpected();
    }
}
