package com.pe.advanced.spring.rest.v1;

import com.pe.advanced.api.json.JsonMapperSingleton;
import com.pe.advanced.api.rest.HeaderConstants;
import com.pe.advanced.api.rest.RestUrl;
import com.pe.advanced.bl.service.ProductsService;
import com.pe.advanced.bl.service.search.ProductQuery;
import com.pe.advanced.dao.api.search.ResultPage;
import com.pe.advanced.domain.exceptions.AuthenticationException;
import com.pe.advanced.domain.exceptions.AuthorizationException;
import com.pe.advanced.domain.exceptions.ConflictException;
import com.pe.advanced.domain.exceptions.NotFoundException;
import com.pe.advanced.domain.product.Product;
import com.pe.advanced.domain.product.ProductStatus;
import com.pe.advanced.spring.exception.GeneralExceptionHandler;
import com.pe.advanced.spring.rest.v1.precondition.IfMatchVersionProvider;
import com.pe.advanced.spring.rest.v1.secured.ProductsRestServiceImpl;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The secured product resource, exercised through the real request pipeline rather than by
 * calling the controller's methods.
 * <p>
 * {@code standaloneSetup} rather than {@code @WebMvcTest}: nothing in this application is
 * component scanned, so a slice has no scanned candidates to filter and would instead import the
 * whole configuration chain, down to a datasource. What matters here is reachable without a
 * context, as long as the message converter is built from the same mapper the application
 * declares as a bean - otherwise these tests would prove a serialization nobody performs.
 */
class ProductsRestServiceImplTestCase {

    private static final UUID REQUESTER = UUID.randomUUID();

    /** Complete on purpose: an incomplete one has its own test below. */
    private static final String BODY =
            "{\"name\":\"A\",\"sku\":\"B\",\"price\":\"1.00\",\"dimensions\":\"10x10x10cm\",\"weight\":450}";

    private ProductsService productsService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.productsService = mock(ProductsService.class);
        this.mockMvc = MockMvcBuilders
                .standaloneSetup(new ProductsRestServiceImpl(productsService, new IfMatchVersionProvider()))
                .setMessageConverters(new JacksonJsonHttpMessageConverter(JsonMapperSingleton.instance.getJsonMapper()))
                .setControllerAdvice(new GeneralExceptionHandler())
                .build();
    }

    /**
     * The one assertion that proves the contract's mapper is what the pipeline uses. A price
     * written as a JSON number would be a document-conformant response and a broken one.
     */
    @Test
    void writesThePriceAsAStringAndTheInstantInThePinnedFormat() throws Exception {
        final var product = product(UUID.randomUUID(), REQUESTER);
        when(productsService.loadById(product.getId())).thenReturn(product);

        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS + "/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("\"price\":\"19.90\"")))
                .andExpect(jsonPath("$.createdAt").value("2026-01-02T03:04:05.006Z"));
    }

    /**
     * The caller is resolved by the service rather than by this controller, so what is asserted
     * here is the translation of the refusal into a status, not the reading of the header. The
     * reading has its own test against the provider; nothing below a running context covers both
     * halves at once, which is a gap worth naming rather than pretending away.
     */
    @Test
    void answersUnauthorizedWhenTheCallerCannotBeIdentified() throws Exception {
        final var id = UUID.randomUUID();
        when(productsService.loadById(id)).thenThrow(new AuthenticationException("Client is not authenticated."));

        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS + "/{id}", id))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    /**
     * Not identified and not permitted are different answers, and the difference is what the
     * caller can do about it: identifying itself again resolves one and never the other.
     */
    @Test
    void answersForbiddenForSomebodyElsesProduct() throws Exception {
        final var id = UUID.randomUUID();
        when(productsService.loadById(id)).thenThrow(new AuthorizationException("Client is not authorized for this operation."));

        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS + "/{id}", id))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void answersNotFoundForAnUnknownIdentification() throws Exception {
        final var id = UUID.randomUUID();
        when(productsService.loadById(id)).thenThrow(new NotFoundException("No such entity."));

        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void refusesAWriteWithoutThePrecondition() throws Exception {
        mockMvc.perform(put(RestUrl.SECURED_PRODUCTS + "/{id}", UUID.randomUUID())
                        .contentType("application/json")
                        .content(BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void refusesAPreconditionThatIsNotAVersion() throws Exception {
        mockMvc.perform(put(RestUrl.SECURED_PRODUCTS + "/{id}", UUID.randomUUID())
                        .header(HeaderConstants.IF_MATCH, "yesterday")
                        .contentType("application/json")
                        .content(BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void passesThePreconditionToTheServiceAndAnswersConflictWhenItIsStale() throws Exception {
        final var id = UUID.randomUUID();
        when(productsService.update(eq(id), any(), eq(7)))
                .thenThrow(new ConflictException("The entity was changed by somebody else since it was read. Read it again and retry."));

        mockMvc.perform(put(RestUrl.SECURED_PRODUCTS + "/{id}", id)
                        .header(HeaderConstants.IF_MATCH, "7")
                        .contentType("application/json")
                        .content(BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    /**
     * The contract numbers pages from one. A caller asking for page one must not be answered with
     * the second page, and a caller counting from zero must be told rather than quietly served.
     */
    @Test
    void translatesTheFirstPageToTheFirstIndex() throws Exception {
        when(productsService.getOwnProducts(any()))
                .thenReturn(new ResultPage<>(0, 0L, List.of()));

        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS)
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());

        final var query = ArgumentCaptor.forClass(ProductQuery.class);
        verify(productsService).getOwnProducts(query.capture());

        assertEquals(0, query.getValue().page());
        assertEquals(20, query.getValue().size());
    }

    /**
     * The bound is declared on the contract's parameter object rather than checked here, so this
     * asserts the detail as well as the status: a violation in a query string binds and fails as
     * a {@code BindException}, which no inherited handler covers, and the symptom of getting that
     * wrong is a 500 rather than a silence.
     */
    @Test
    void refusesAPageBelowTheFirstOne() throws Exception {
        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS)
                        .param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'page'")));
    }

    @Test
    void refusesAPageLargerThanTheContractAllows() throws Exception {
        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS)
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'size'")));
    }

    /**
     * Neither instant is wrong on its own, which is the whole point: only their order is, and a
     * constraint handed one field at a time cannot see it. The violation has no field to name,
     * so it arrives as a global error, and reading only the field errors would answer 400 with
     * an empty detail.
     */
    @Test
    void refusesADateRangeThatEndsBeforeItBegins() throws Exception {
        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS)
                        .param("createdAfter", "2026-03-04T05:06:07.008Z")
                        .param("createdBefore", "2026-01-02T03:04:05.006Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'createdAfter'")))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'createdBefore'")));
    }

    /**
     * An instant Spring cannot parse fails while binding rather than while validating, and lands
     * in the same binding result as a violated constraint. Before the handler covered that
     * result, this was a 500.
     * <p>
     * Spring's own message for a conversion failure is written for whoever wrote the server: it
     * names the Java types involved and the annotations sitting on the target. Passing it
     * through would tell a client what the server is built out of, so what it asserts here is
     * as much what the response does not say as what it does.
     */
    @Test
    void refusesAnInstantItCannotParse() throws Exception {
        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS)
                        .param("createdAfter", "the fourth of March"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'createdAfter'")))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("the fourth of March")))
                .andExpect(jsonPath("$.detail").value(Matchers.not(Matchers.containsString("java."))))
                .andExpect(jsonPath("$.detail").value(Matchers.not(Matchers.containsString("io.swagger"))));
    }

    /**
     * One end of the range is a complete request. Everything created since a date is the ordinary
     * way to ask, and the missing end must not be reported as a mistake.
     */
    @Test
    void acceptsARangeWithOnlyOneEnd() throws Exception {
        when(productsService.getOwnProducts(any()))
                .thenReturn(new ResultPage<>(0, 0L, List.of()));

        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS)
                        .param("createdAfter", "2026-01-02T03:04:05.006Z"))
                .andExpect(status().isOk());

        final var query = ArgumentCaptor.forClass(ProductQuery.class);
        verify(productsService).getOwnProducts(query.capture());

        assertEquals(Instant.parse("2026-01-02T03:04:05.006Z"), query.getValue().createdAfter());
        assertNull(query.getValue().createdBefore());
    }

    /**
     * Both arguments are wrong, and both are reported. One violation at a time turns a single
     * mistake into a conversation.
     */
    @Test
    void reportsEveryPagingArgumentItRefuses() throws Exception {
        mockMvc.perform(get(RestUrl.SECURED_PRODUCTS)
                        .param("page", "0")
                        .param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'page'")))
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'size'")));
    }

    /**
     * The domain holds the weight as a primitive, so a body without one would be unboxed from
     * null and answer 500. The contract declares the field required, so the rejection happens
     * before any of this code runs, and the response names the field rather than the failure.
     */
    @Test
    void refusesABodyWithoutTheWeightTheContractRequires() throws Exception {
        mockMvc.perform(put(RestUrl.SECURED_PRODUCTS + "/{id}", UUID.randomUUID())
                        .header(HeaderConstants.IF_MATCH, "1")
                        .contentType("application/json")
                        .content("{\"name\":\"A\",\"sku\":\"B\",\"price\":\"1.00\",\"dimensions\":\"10x10x10cm\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("'weight'")));
    }

    private static Product product(UUID id, UUID owner) {
        final var createdAt = Instant.parse("2026-01-02T03:04:05.006Z");
        final var product = new Product(id, createdAt, createdAt, ProductStatus.ACTIVE);
        product.setName("A product");
        product.setSku("SKU-1");
        product.setPrice(new BigDecimal("19.90"));
        product.setCreatedById(owner);
        return product;
    }
}
