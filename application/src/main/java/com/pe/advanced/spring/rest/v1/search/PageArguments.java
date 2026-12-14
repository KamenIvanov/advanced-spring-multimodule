package com.pe.advanced.spring.rest.v1.search;

/**
 * The two paging values as the layer behind the web wants them.
 * <p>
 * The contract numbers pages from one, because that is what a reader of a catalogue counts in,
 * and the search layer numbers them from zero. The subtraction lives here and nowhere else.
 * <p>
 * The bounds used to live here too, as two hand-written checks that threw. They are constraints
 * on the contract's parameter object now, which is where a client can read them, so what is left
 * here is only the part a constraint cannot express: a query string can send {@code page=}, which
 * binds to null rather than to the field's default, and null satisfies every constraint there is.
 */
public final class PageArguments {

    private static final int FIRST_PAGE = 1;
    private static final int DEFAULT_SIZE = 20;

    private PageArguments() {
        // Static
    }

    /**
     * An absent page is the first one.
     */
    public static int index(Integer page) {
        if (page == null) {
            return 0;
        }

        return page - FIRST_PAGE;
    }

    /**
     * An absent size is the default one.
     */
    public static int size(Integer size) {
        return size == null ? DEFAULT_SIZE : size;
    }
}
