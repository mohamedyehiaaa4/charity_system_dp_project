package com.fooddonation.service;

import java.util.Locale;

/**
 * Checks and tidies the contact details of an account. Shared by the admin's Users page and the
 * volunteer sign-up, so both accept exactly the same input.
 */
final class ContactRules {
    /** name@domain.tld, already in lower case. */
    private static final String EMAIL = "[a-z0-9_%+-]+(\\.[a-z0-9_%+-]+)*@([a-z0-9]([a-z0-9-]*[a-z0-9])?\\.)+[a-z]{2,}";
    /** Egyptian mobile number: 010, 011, 012 or 015, then 8 digits. */
    private static final String PHONE = "01[0125][0-9]{8}";

    private ContactRules() {
    }

    /** The trimmed text; empty text is refused. */
    static String text(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    static String email(String email) {
        String clean = text(email, "Email").toLowerCase(Locale.ROOT);
        if (!clean.matches(EMAIL)) {
            throw new IllegalArgumentException("Email must look like name@example.com");
        }
        return clean;
    }

    /** Saved as 01xxxxxxxxx: no spaces or dashes, and +20 or 0020 becomes 0. */
    static String phone(String phone) {
        String clean = text(phone, "Phone").replaceAll("[\\s-]", "").replaceFirst("^(\\+20|0020)", "0");
        if (!clean.matches(PHONE)) {
            throw new IllegalArgumentException("Phone must look like 01012345678 or +201012345678");
        }
        return clean;
    }
}
