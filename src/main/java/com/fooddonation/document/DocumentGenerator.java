package com.fooddonation.document;

/**
 * Template Method pattern (owner: Resha). generate() is the fixed skeleton every document follows:
 * header, title, body, footer. Subclasses fill in the steps and can't change their order.
 */
public abstract class DocumentGenerator {

    /** The template method. */
    public final String generate() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    protected abstract String title();

    protected abstract String body();

    /** Hook: the charity's letterhead. Subclasses may override it. */
    protected String header() {
        return "";
    }

    /** Hook: closing lines. Subclasses may override it. */
    protected String footer() {
        return "";
    }
}
