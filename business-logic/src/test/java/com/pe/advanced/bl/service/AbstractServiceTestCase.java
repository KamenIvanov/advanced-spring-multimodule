package com.pe.advanced.bl.service;

import com.pe.advanced.domain.exceptions.AuthenticationException;
import com.pe.advanced.domain.requester.CurrentRequesterProvider;
import com.pe.advanced.domain.requester.Requester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * The services take the requester from a provider rather than as an argument, so every service
 * test needs one. It is stubbed leniently because most tests never ask who is calling, and the
 * ones that do all want the same answer.
 */
@ExtendWith(MockitoExtension.class)
public abstract class AbstractServiceTestCase {

    @Mock
    protected CurrentRequesterProvider currentRequesterProvider;

    protected UUID requesterId;
    protected UUID alternativeRequesterId;

    @BeforeEach
    protected void setUpAbstractService() {
        this.requesterId = UUID.randomUUID();
        this.alternativeRequesterId = UUID.randomUUID();
        lenient().when(currentRequesterProvider.getCurrent()).thenReturn(new Requester(requesterId));
    }

    /**
     * An unidentified caller never produces a {@link Requester}; the provider refuses instead.
     * The services are expected to let that through rather than translate it, because an
     * operation that cannot name its caller has nothing to decide.
     */
    protected void withoutAnIdentifiedCaller() {
        when(currentRequesterProvider.getCurrent())
                .thenThrow(new AuthenticationException("Client is not authenticated."));
    }
}
