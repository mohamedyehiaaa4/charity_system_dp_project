package com.fooddonation.document;

import com.fooddonation.model.user.User;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Template Method pattern (owner: Resha). generate() is the fixed skeleton every document follows:
 * header, title, body, footer. Subclasses fill in the steps and can't change their order.
 */
public abstract class DocumentGenerator {
    protected static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    protected static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** The template method. final, so no document can skip a step or change the order. */
    public final String generate() {
        String title = title();
        List<String> parts = new ArrayList<>();
        parts.add(header());
        parts.add(title + "\n" + "=".repeat(title.length()));
        parts.add(body());
        parts.add(footer());
        parts.removeIf(String::isBlank);   // a hook left empty adds no blank lines
        return String.join("\n\n", parts);
    }

    /** Step: the document's name, e.g. "Donation receipt R-2026-000012". */
    protected abstract String title();

    /** Step: the document's own content. */
    protected abstract String body();

    /** Hook: the charity's letterhead. Subclasses may override it. */
    protected String header() {
        return "Kheir - Food Donation Management";
    }

    /** Hook: closing lines. Subclasses may override it. */
    protected String footer() {
        return "";
    }

    // ---- small helpers the documents share

    /** "Name (email)", or just the name when there is no email. */
    protected static String person(User user) {
        return user.getEmail() == null ? user.getName() : user.getName() + " (" + user.getEmail() + ")";
    }

    /** 12.0 -> "12", 12.50 -> "12.5". */
    protected static String number(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    /** INSTITUTION -> "Institution". */
    protected static String label(Enum<?> value) {
        String name = value.name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
